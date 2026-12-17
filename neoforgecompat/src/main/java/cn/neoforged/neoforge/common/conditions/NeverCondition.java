package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;

/** NeoForge 兼容层：恒假条件。 */
public final class NeverCondition implements ICondition {
  public static final NeverCondition INSTANCE = new NeverCondition();
  public static final MapCodec<NeverCondition> CODEC = MapCodec.unit(INSTANCE).stable();

  private NeverCondition() {
  }

  @Override
  public boolean test(IContext context) {
    return false;
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "never";
  }
}
