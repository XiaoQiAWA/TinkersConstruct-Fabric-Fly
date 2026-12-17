package cn.neoforged.neoforge.common.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;

/**
 * NeoForge 兼容层：JSON 可序列化的生物群系修改器。
 */
public interface BiomeModifier {
  /** 按类型名（{@code neoforge:add_features} 等）分发的编解码器。 */
  Codec<BiomeModifier> DIRECT_CODEC = Identifier.CODEC.<BiomeModifier>dispatch(
      modifier -> {
        Identifier id = idForCodec(modifier.codec());
        if (id == null) {
          throw new IllegalStateException("Unregistered biome modifier type: " + modifier);
        }
        return id;
      },
      id -> {
        MapCodec<? extends BiomeModifier> codec = CustomRegistries
            .<MapCodec<? extends BiomeModifier>>get(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, id).orElse(null);
        if (codec == null) {
          throw new IllegalArgumentException("Unknown biome modifier type: " + id);
        }
        return codec;
      });

  void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder);

  MapCodec<? extends BiomeModifier> codec();

  enum Phase {
    ADD,
    REMOVE,
    MODIFY
  }

  private static Identifier idForCodec(MapCodec<? extends BiomeModifier> codec) {
    for (Map.Entry<Identifier, MapCodec<? extends BiomeModifier>> entry :
        CustomRegistries.<MapCodec<? extends BiomeModifier>>values(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS).entrySet()) {
      if (entry.getValue() == codec) {
        return entry.getKey();
      }
    }
    return null;
  }
}
