package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;

/** NeoForge 兼容层：恒真条件。 */
public final class AlwaysCondition implements ICondition {
  public static final AlwaysCondition INSTANCE = new AlwaysCondition();
  public static final MapCodec<AlwaysCondition> CODEC = MapCodec.unit(INSTANCE).stable();

  private AlwaysCondition() {
  }

  @Override
  public boolean test(IContext context) {
    return true;
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "always";
  }
}
