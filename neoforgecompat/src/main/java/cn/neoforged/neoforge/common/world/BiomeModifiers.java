package cn.neoforged.neoforge.common.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import cn.neoforged.neoforge.common.NeoForgeMod;

/**
 * NeoForge 兼容层：内置生物群系修改器。
 */
public final class BiomeModifiers {
  private BiomeModifiers() {
  }

  /** 向生物群系添加已放置特征。 */
  public record AddFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features,
                                         Decoration step) implements BiomeModifier {
    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      if (phase == Phase.ADD && this.biomes.contains(biome)) {
        BiomeGenerationSettingsBuilder generationSettings = builder.getGenerationSettings();
        this.features.forEach(holder -> generationSettings.addFeature(this.step, holder));
      }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
      return NeoForgeMod.ADD_FEATURES_BIOME_MODIFIER_TYPE.get();
    }
  }

  /** 向生物群系添加生物生成。 */
  public record AddSpawnsBiomeModifier(HolderSet<Biome> biomes, WeightedList<SpawnerData> spawners) implements BiomeModifier {
    public static AddSpawnsBiomeModifier singleSpawn(HolderSet<Biome> biomes, Weighted<SpawnerData> spawner) {
      return new AddSpawnsBiomeModifier(biomes, WeightedList.<SpawnerData>of(spawner));
    }

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      if (phase == Phase.ADD && this.biomes.contains(biome)) {
        MobSpawnSettingsBuilder spawns = builder.getMobSpawnSettings();
        for (Weighted<SpawnerData> spawner : this.spawners.unwrap()) {
          EntityType<?> type = spawner.value().type();
          spawns.addSpawn(type, spawner.weight(), spawner.value().count());
        }
      }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
      return NeoForgeMod.ADD_SPAWNS_BIOME_MODIFIER_TYPE.get();
    }
  }
}
