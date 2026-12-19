package cn.neoforged.neoforge.common.conditions;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;

/** NeoForge 兼容层：条件编解码器注册表。 */
public final class Conditions {
  /** 以 {@code type} 字段分发的条件编解码器。 */
  public static final Codec<ICondition> CODEC = new Codec<>() {
    @Override
    public <T> DataResult<Pair<ICondition, T>> decode(DynamicOps<T> ops, T input) {
      return ops.getMap(input).flatMap(map -> {
        T typeKey = ops.createString("type");
        T typeValue = map.get(typeKey);
        if (typeValue == null) {
          return DataResult.error(() -> "Missing condition type");
        }
        return Codec.STRING.parse(ops, typeValue).flatMap(typeName -> {
          Identifier id = Identifier.tryParse(typeName);
          MapCodec<? extends ICondition> codec = id == null ? null : byId(id);
          if (codec == null) {
            return DataResult.error(() -> "Unknown condition type: " + typeName);
          }
          @SuppressWarnings("unchecked")
          MapCodec<ICondition> typed = (MapCodec<ICondition>) codec;
          T remainder = ops.createMap(map.entries().filter(pair -> !pair.getFirst().equals(typeKey)));
          return ops.getMap(remainder).flatMap(mapLike -> typed.decode(ops, mapLike))
            .map(result -> Pair.of(result, input));
        });
      });
    }

    @Override
    public <T> DataResult<T> encode(ICondition input, DynamicOps<T> ops, T prefix) {
      MapCodec<? extends ICondition> codec = input.codec();
      Identifier id = idFor(codec);
      if (id == null) {
        return DataResult.error(() -> "Unregistered condition codec for " + input);
      }
      @SuppressWarnings("unchecked")
      MapCodec<ICondition> typed = (MapCodec<ICondition>) codec;
      DataResult<T> encoded = typed.codec().encodeStart(ops, input);
      return encoded.flatMap(value -> ops.getMap(value).flatMap(map -> {
        java.util.List<Pair<T, T>> entries = new java.util.ArrayList<>();
        entries.add(Pair.of(ops.createString("type"), ops.createString(id.toString())));
        map.entries().forEach(entries::add);
        return DataResult.success(ops.createMap(entries.stream()));
      }));
    }
  };

  private static boolean bootstrapped;

  /** 注册 NeoForge 内置条件，必须早于任何条件解析。 */
  public static void bootstrap() {
    if (bootstrapped) {
      return;
    }
    bootstrapped = true;
    register("always", AlwaysCondition.CODEC);
    register("never", NeverCondition.CODEC);
    register("not", NotCondition.CODEC);
    register("and", AndCondition.CODEC);
    register("or", OrCondition.CODEC);
    register("mod_loaded", ModLoadedCondition.CODEC);
    register("item_exists", ItemExistsCondition.CODEC);
    register("tag_empty", TagEmptyCondition.CODEC);
    register("tag_filled", TagFilledCondition.CODEC);
    register("registered", RegisteredCondition.CODEC);
    register("feature_flags_enabled", FeatureFlagsEnabledCondition.CODEC);
  }

  private Conditions() {
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void register(String name, MapCodec<? extends ICondition> codec) {
    CustomRegistries.register((net.minecraft.resources.ResourceKey) NeoForgeRegistries.Keys.CONDITION_CODECS,
      Identifier.fromNamespaceAndPath("neoforge", name), codec);
  }

  @SuppressWarnings("unchecked")
  public static MapCodec<? extends ICondition> byId(Identifier id) {
    return (MapCodec<? extends ICondition>) CustomRegistries.get(NeoForgeRegistries.Keys.CONDITION_CODECS, id).orElse(null);
  }

  @SuppressWarnings("unchecked")
  public static Identifier idFor(MapCodec<?> codec) {
    for (Map.Entry<Identifier, MapCodec<? extends ICondition>> entry :
      CustomRegistries.<MapCodec<? extends ICondition>>values(NeoForgeRegistries.Keys.CONDITION_CODECS).entrySet()) {
      if (entry.getValue() == codec) {
        return entry.getKey();
      }
    }
    return null;
  }

  /** 将条件编码为 JSON，便于调试与数据生成。 */
  public static JsonElement encode(ICondition condition) {
    return CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, condition)
      .getOrThrow(error -> new IllegalArgumentException("Failed to encode condition: " + error));
  }
}
