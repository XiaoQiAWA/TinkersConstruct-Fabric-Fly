package cn.neoforged.neoforge.common.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/** NeoForge 兼容层：全局战利品修改器数据生成基类。 */
public abstract class GlobalLootModifierProvider implements DataProvider {
  protected final PackOutput output;
  protected final String modid;
  protected final net.minecraft.core.HolderLookup.Provider registries;

  protected GlobalLootModifierProvider(PackOutput output, String modid) {
    this.output = output;
    this.modid = modid;
    this.registries = net.minecraft.core.RegistryAccess.EMPTY;
  }

  protected GlobalLootModifierProvider(PackOutput output, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> lookupProvider, String modid) {
    this.output = output;
    this.modid = modid;
    this.registries = lookupProvider.join();
  }

  private final java.util.Map<String, cn.neoforged.neoforge.common.loot.IGlobalLootModifier> modifiers = new java.util.LinkedHashMap<>();

  @Override
  public CompletableFuture<?> run(CachedOutput cache) {
    start();
    java.util.List<CompletableFuture<?>> futures = new java.util.ArrayList<>();
    Path root = output.getOutputFolder();
    for (java.util.Map.Entry<String, cn.neoforged.neoforge.common.loot.IGlobalLootModifier> entry : modifiers.entrySet()) {
      Path file = root.resolve("data/" + modid + "/loot_modifiers/" + entry.getKey() + ".json");
      JsonElement json = toJson(cn.neoforged.neoforge.common.loot.LootModifierCodecs.CODEC, entry.getValue());
      futures.add(DataProvider.saveStable(cache, json, file));
    }
    return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
  }

  /** 子类在此记录要生成的战利品修改器。 */
  protected void start() {
  }

  /** 记录一个全局战利品修改器。 */
  protected void add(String name, cn.neoforged.neoforge.common.loot.IGlobalLootModifier modifier) {
    if (modifiers.putIfAbsent(name, modifier) != null) {
      throw new IllegalStateException("Duplicate global loot modifier " + name);
    }
  }

  @Override
  public String getName() {
    return "Global Loot Modifier Provider: " + modid;
  }

  protected JsonElement toJson(com.mojang.serialization.Codec<?> codec, Object value) {
    @SuppressWarnings("unchecked")
    com.mojang.serialization.Codec<Object> typed = (com.mojang.serialization.Codec<Object>) codec;
    // 条件/函数里含有标签集合与注册表引用，需要带注册表上下文的 Ops 才能编码。
    return typed.encodeStart(net.minecraft.resources.RegistryOps.create(JsonOps.INSTANCE, registries), value).getOrThrow();
  }

  protected Path path() {
    return output.getOutputFolder();
  }
}
