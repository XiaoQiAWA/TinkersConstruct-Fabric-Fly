package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** NeoForge 兼容层：物品标签非空时成立。 */
public record TagFilledCondition(TagKey<Item> tag) implements ICondition {
  public static final MapCodec<TagFilledCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
    .group(TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(TagFilledCondition::tag))
    .apply(builder, TagFilledCondition::new));

  @Override
  public boolean test(IContext context) {
    return !context.getTag(tag).isEmpty();
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "tag_filled[" + tag + "]";
  }
}
