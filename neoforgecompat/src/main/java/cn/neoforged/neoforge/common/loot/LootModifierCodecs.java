package cn.neoforged.neoforge.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;

/** NeoForge 兼容层：战利品修改器编解码器分发。 */
public final class LootModifierCodecs {
  public static final String TYPE_KEY = "type";

  public static final Codec<IGlobalLootModifier> CODEC = new Codec<>() {
    @Override
    public <T> com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<IGlobalLootModifier, T>> decode(
      com.mojang.serialization.DynamicOps<T> ops, T input) {
      return ops.getMap(input).flatMap(map -> {
        T typeKey = ops.createString(TYPE_KEY);
        T typeValue = map.get(typeKey);
        if (typeValue == null) {
          return com.mojang.serialization.DataResult.error(() -> "Missing loot modifier type");
        }
        return Codec.STRING.parse(ops, typeValue).flatMap(typeName -> {
          Identifier id = Identifier.tryParse(typeName);
          MapCodec<? extends IGlobalLootModifier> codec = id == null ? null : byId(id);
          if (codec == null) {
            return com.mojang.serialization.DataResult.error(() -> "Unknown loot modifier type: " + typeName);
          }
          T remainder = ops.createMap(map.entries().filter(pair -> !pair.getFirst().equals(typeKey)));
          return ops.getMap(remainder).flatMap(mapLike -> ((com.mojang.serialization.MapCodec<IGlobalLootModifier>) codec).decode(ops, mapLike))
            .map(result -> com.mojang.datafixers.util.Pair.of(result, input));
        });
      });
    }

    @Override
    public <T> com.mojang.serialization.DataResult<T> encode(IGlobalLootModifier input,
                                                             com.mojang.serialization.DynamicOps<T> ops, T prefix) {
      MapCodec<? extends IGlobalLootModifier> codec = input.codec();
      Identifier id = idFor(codec);
      if (id == null) {
        return com.mojang.serialization.DataResult.error(() -> "Unregistered loot modifier codec");
      }
      @SuppressWarnings("unchecked")
      MapCodec<IGlobalLootModifier> typed = (MapCodec<IGlobalLootModifier>) codec;
      return typed.codec().encodeStart(ops, input).flatMap(encoded -> ops.getMap(encoded).flatMap(map -> {
        java.util.List<com.mojang.datafixers.util.Pair<T, T>> entries = new java.util.ArrayList<>();
        entries.add(com.mojang.datafixers.util.Pair.of(ops.createString(TYPE_KEY), ops.createString(id.toString())));
        map.entries().forEach(entries::add);
        return com.mojang.serialization.DataResult.success(ops.createMap(entries.stream()));
      }));
    }
  };

  private LootModifierCodecs() {
  }

  @SuppressWarnings("unchecked")
  private static MapCodec<? extends IGlobalLootModifier> byId(Identifier id) {
    return (MapCodec<? extends IGlobalLootModifier>) CustomRegistries.get(
      NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, id).orElse(null);
  }

  private static Identifier idFor(MapCodec<?> codec) {
    for (Map.Entry<Identifier, MapCodec<? extends IGlobalLootModifier>> entry :
      CustomRegistries.<MapCodec<? extends IGlobalLootModifier>>values(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS).entrySet()) {
      if (entry.getValue() == codec) {
        return entry.getKey();
      }
    }
    return null;
  }
}
