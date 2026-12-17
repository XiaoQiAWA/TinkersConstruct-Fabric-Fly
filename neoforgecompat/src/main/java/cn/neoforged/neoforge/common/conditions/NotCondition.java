package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** NeoForge 兼容层：条件取反。 */
public record NotCondition(ICondition value) implements ICondition {
  public static final MapCodec<NotCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
    .group(ICondition.CODEC.fieldOf("value").forGetter(NotCondition::value))
    .apply(builder, NotCondition::new));

  @Override
  public boolean test(IContext context) {
    return !value.test(context);
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "!" + value;
  }
}
