package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

/** NeoForge 兼容层：全部条件成立时成立。 */
public record AndCondition(List<ICondition> values) implements ICondition {
  public static final MapCodec<AndCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
    .group(ICondition.LIST_CODEC.fieldOf("values").forGetter(AndCondition::values))
    .apply(builder, AndCondition::new));

  @Override
  public boolean test(IContext context) {
    for (ICondition condition : values) {
      if (!condition.test(context)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "and" + values;
  }
}
