package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

/** NeoForge 兼容层：任意条件成立时成立。 */
public record OrCondition(List<ICondition> values) implements ICondition {
  public static final MapCodec<OrCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
    .group(ICondition.LIST_CODEC.fieldOf("values").forGetter(OrCondition::values))
    .apply(builder, OrCondition::new));

  @Override
  public boolean test(IContext context) {
    for (ICondition condition : values) {
      if (condition.test(context)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "or" + values;
  }
}
