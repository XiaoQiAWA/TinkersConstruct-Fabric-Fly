package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** NeoForge 兼容层：物品存在时成立。 */
public record ItemExistsCondition(Identifier item) implements ICondition {
  public static final MapCodec<ItemExistsCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
    .group(Identifier.CODEC.fieldOf("item").forGetter(ItemExistsCondition::item))
    .apply(builder, ItemExistsCondition::new));

  @Override
  public boolean test(IContext context) {
    return BuiltInRegistries.ITEM.containsKey(item);
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "item_exists[" + item + "]";
  }
}
