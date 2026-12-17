package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** NeoForge 兼容层：标签为空时成立。 */
public record TagEmptyCondition<T>(TagKey<T> tag) implements ICondition {
  public static final MapCodec<TagEmptyCondition<?>> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
    .group(Identifier.CODEC.optionalFieldOf("registry", Registries.ITEM.identifier())
        .forGetter(condition -> condition.tag().registry().identifier()),
      Identifier.CODEC.fieldOf("tag").forGetter(condition -> condition.tag().location()))
    .apply(instance, TagEmptyCondition::new));

  private TagEmptyCondition(Identifier registryType, Identifier tagName) {
    this(TagKey.create(ResourceKey.createRegistryKey(registryType), tagName));
  }

  @Override
  public boolean test(IContext context) {
    return context.getTag(this.tag).isEmpty();
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "tag_empty[" + tag + "]";
  }
}
