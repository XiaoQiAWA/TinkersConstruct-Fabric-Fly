package cn.neoforged.neoforge.common.world;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.ArrayList;
import java.util.List;

/** NeoForge 兼容层：生物群系生成设置构建器。 */
public final class BiomeGenerationSettingsBuilder {
  private final List<GenerationStep.Decoration> steps = new ArrayList<>();
  private final List<Holder<PlacedFeature>> features = new ArrayList<>();

  public BiomeGenerationSettingsBuilder addFeature(GenerationStep.Decoration step, Holder<PlacedFeature> feature) {
    steps.add(step);
    features.add(feature);
    return this;
  }

  public BiomeGenerationSettingsBuilder addFeature(GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
    steps.add(step);
    return this;
  }

  public List<Holder<PlacedFeature>> getFeatures() {
    return features;
  }
}
