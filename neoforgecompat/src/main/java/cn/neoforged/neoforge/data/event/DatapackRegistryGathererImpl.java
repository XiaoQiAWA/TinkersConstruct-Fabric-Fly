package cn.neoforged.neoforge.data.event;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 兼容层：Fabric 数据生成使用的数据包注册表收集器。
 *
 * <p>借助原版 {@link RegistrySetBuilder} 完成跨注册表引用解析，
 * 再把生成的条目按 {@code data/<namespace>/<registry>/<path>.json} 写出，
 * 输出格式与 NeoForge 的数据生成一致。</p>
 */
public final class DatapackRegistryGathererImpl implements GlobalDatapackRegistryGatherer {
  private static final Logger LOG = LoggerFactory.getLogger("NeoForgeCompat/Datagen");
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  /** 各数据包注册表对应的元素编解码器。 */
  private static final Map<ResourceKey<? extends Registry<?>>, Codec<?>> CODECS = collectCodecs();

  private final Set<ResourceKey<? extends Registry<?>>> managed = new LinkedHashSet<>();
  private final List<java.util.function.Consumer<RegistrySetBuilder>> pending = new java.util.ArrayList<>();
  private final Set<String> namespaces = new LinkedHashSet<>();
  private final Path output;
  private final HolderLookup.Provider base;
  private HolderLookup.Provider generated;
  private HolderLookup.Provider merged;

  public DatapackRegistryGathererImpl(Path output, HolderLookup.Provider base, String modId) {
    this.output = output;
    this.base = base;
    this.namespaces.add(modId);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static Map<ResourceKey<? extends Registry<?>>, Codec<?>> collectCodecs() {
    Map<ResourceKey<? extends Registry<?>>, Codec<?>> map = new HashMap<>();
    for (List<RegistryDataLoader.RegistryData<?>> registries : List.of(
      RegistryDataLoader.WORLD_REGISTRIES,
      RegistryDataLoader.DIMENSION_REGISTRIES,
      RegistryDataLoader.RELOADABLE_REGISTRIES,
      RegistryDataLoader.SYNCHRONIZED_REGISTRIES)) {
      for (RegistryDataLoader.RegistryData<?> data : registries) {
        map.put((ResourceKey) data.key(), data.elementCodec());
      }
    }
    map.putIfAbsent(Registries.LOOT_TABLE, LootTable.DIRECT_CODEC);
    map.putIfAbsent(Registries.ADVANCEMENT, Advancement.CODEC);
    map.putIfAbsent(Registries.RECIPE, Recipe.DIRECT_CODEC);
    return Map.copyOf(map);
  }

  @Override
  public <T> DatapackRegistryGatherer add(ResourceKey<? extends Registry<T>> registryKey, SingleRegistryBootstrap<T> bootstrap) {
    managed.add(registryKey);
    pending.add(builder -> builder.add(registryKey, bootstrap));
    return this;
  }

  @Override
  public DatapackRegistryGatherer add(MultiRegistryBootstrap bootstrap) {
    managed.addAll(bootstrap.requestedRegistries());
    pending.add(builder -> builder.add(bootstrap));
    return this;
  }

  @Override
  public DatapackRegistryGatherer gatherFor(String modId, String... modIds) {
    namespaces.add(modId);
    namespaces.addAll(List.of(modIds));
    return this;
  }

  /** 构建包含生成条目的全部注册表查询，供其他数据提供器使用。 */
  public HolderLookup.Provider build() {
    HolderLookup.Provider generated = generated();
    if (merged == null) {
      Map<ResourceKey<? extends Registry<?>>, HolderLookup.RegistryLookup<?>> lookups = new LinkedHashMap<>();
      // 内建注册表使用真实注册表实例，保证条目里的 Holder 与注册表身份一致（否则编码会报未注册 Holder）。
      RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)
        .listRegistries().forEach(lookup -> lookups.put(keyOf(lookup), lookup));
      base.listRegistries().forEach(lookup -> lookups.putIfAbsent(keyOf(lookup), lookup));
      generated.listRegistries().forEach(lookup -> lookups.put(keyOf(lookup), lookup));
      merged = HolderLookup.Provider.create(lookups.values().stream());
    }
    return merged;
  }

  private HolderLookup.Provider generated() {
    if (generated == null) {
      RegistrySetBuilder inner = new RegistrySetBuilder();
      // 先预载基础注册表里同名注册表的原版条目：战利品表校验等流程需要看到原版内容，
      // 而 RegistrySetBuilder 不允许同一注册表同时存在于基础与构建器中。
      for (ResourceKey<? extends Registry<?>> key : managed) {
        preloadVanilla(inner, key);
      }
      pending.forEach(consumer -> consumer.accept(inner));
      HolderLookup.Provider buildBase = HolderLookup.Provider.create(
        base.listRegistries().filter(lookup -> !managed.contains(keyOf(lookup))));
      generated = inner.build(buildBase);
    }
    return generated;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private void preloadVanilla(RegistrySetBuilder inner, ResourceKey<? extends Registry<?>> key) {
    Object raw = base.lookup((ResourceKey) key).orElse(null);
    if (!(raw instanceof HolderLookup.RegistryLookup<?> lookup)) {
      return;
    }
    inner.add((ResourceKey) key, (SingleRegistryBootstrap) context ->
      lookup.listElements().forEach(holder -> context.register(holder.key(), holder.value())));
  }

  /** 把收集到的注册表条目写入数据包。 */
  public void generate() {
    HolderLookup.Provider generated = generated();
    RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, build());
    for (ResourceKey<? extends Registry<?>> key : managed) {
      Codec<?> codec = CODECS.get(key);
      if (codec == null) {
        LOG.warn("No element codec registered for datapack registry {}, skipping", key.identifier());
        continue;
      }
      writeRegistry(generated, key, codec, ops);
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private <T> void writeRegistry(HolderLookup.Provider provider, ResourceKey<? extends Registry<?>> key,
                                 Codec<?> codec, RegistryOps<JsonElement> ops) {
    HolderLookup.RegistryLookup<T> lookup = provider.lookupOrThrow((ResourceKey) key);
    Codec<T> elementCodec = (Codec<T>) codec;
    lookup.listElements().forEach(holder -> writeElement(key, holder, elementCodec, ops));
  }

  private <T> void writeElement(ResourceKey<? extends Registry<?>> registryKey, Holder.Reference<T> holder,
                                Codec<T> codec, RegistryOps<JsonElement> ops) {
    ResourceKey<T> key = holder.key();
    Identifier id = key.identifier();
    if (!namespaces.contains(id.getNamespace())) {
      return;
    }
    JsonElement json;
    try {
      json = codec.encodeStart(ops, holder.value())
        .getOrThrow(message -> new IllegalStateException("Failed to encode " + id + ": " + message));
    } catch (RuntimeException exception) {
      LOG.error("Failed to generate datapack entry {} in {}", id, registryKey.identifier(), exception);
      return;
    }
    json = neocompat$injectConditions(registryKey, id, json, ops);
    Path file = output.resolve("data").resolve(id.getNamespace())
      .resolve(registryKey.identifier().getPath()).resolve(id.getPath() + ".json");
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, GSON.toJson(json), StandardCharsets.UTF_8);
    } catch (IOException exception) {
      throw new java.io.UncheckedIOException("Failed to write " + file, exception);
    }
  }

  /** 把配方/进度在生成时登记的数据包条件写入 JSON 的 {@code neoforge:conditions} 字段。 */
  private static JsonElement neocompat$injectConditions(ResourceKey<? extends Registry<?>> registryKey, Identifier id,
                                                         JsonElement json, RegistryOps<JsonElement> ops) {
    if (!registryKey.equals(Registries.RECIPE) && !registryKey.equals(Registries.ADVANCEMENT)) {
      return json;
    }
    List<cn.neoforged.neoforge.common.conditions.ICondition> conditions =
      cn.neoforged.neoforge.common.extensions.IRecipeOutputExtension.conditionsFor(id);
    if (conditions.isEmpty() || !json.isJsonObject()) {
      return json;
    }
    JsonElement conditionsJson = cn.neoforged.neoforge.common.conditions.ICondition.LIST_CODEC
      .encodeStart(ops, conditions)
      .getOrThrow(message -> new IllegalStateException("Failed to encode conditions for " + id + ": " + message));
    com.google.gson.JsonObject result = new com.google.gson.JsonObject();
    result.add(cn.neoforged.neoforge.common.conditions.ConditionalOps.DEFAULT_CONDITIONS_KEY, conditionsJson);
    json.getAsJsonObject().entrySet().forEach(entry -> result.add(entry.getKey(), entry.getValue()));
    return result;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static ResourceKey<? extends Registry<?>> keyOf(HolderLookup.RegistryLookup<?> lookup) {
    return (ResourceKey) lookup.key();
  }
}
