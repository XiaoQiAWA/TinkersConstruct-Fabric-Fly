package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

/** NeoForge 兼容层：指定功能开关全部启用时成立。 */
public record FeatureFlagsEnabledCondition(FeatureFlagSet flags) implements ICondition {
  public static final MapCodec<FeatureFlagsEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    FeatureFlags.CODEC.fieldOf("flags").forGetter(FeatureFlagsEnabledCondition::flags)).apply(instance, FeatureFlagsEnabledCondition::new));

  public FeatureFlagsEnabledCondition {
    if (flags.isEmpty()) {
      throw new IllegalArgumentException("FeatureFlagsEnabledCondition requires a non-empty feature flag set");
    }
  }

  @Override
  public boolean test(IContext context) {
    return flags.isSubsetOf(context.enabledFeatures());
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }
}
