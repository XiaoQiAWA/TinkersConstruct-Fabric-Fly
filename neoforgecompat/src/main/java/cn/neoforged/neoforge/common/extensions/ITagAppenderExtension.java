package cn.neoforged.neoforge.common.extensions;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagAppender;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;

/** 兼容层：注入到 {@link TagAppender} 的 NeoForge 扩展。 */
public interface ITagAppenderExtension<T> {
  private TagAppender<T> self() {
    return (TagAppender<T>) this;
  }

  private FabricTagAppender<T> fabric() {
    return (FabricTagAppender<T>) this;
  }

  /**
   * 一次添加多个标签引用。
   *
   * <p>写成可选引用：{@code c:} 约定标签由 NeoForge 生成，Fabric 侧并不存在这些基础定义，
   * 可选引用既不会让数据生成失败，也能在其他模组提供同名标签时正常生效。</p>
   */
  @SuppressWarnings("unchecked")
  default TagAppender<T> addTags(TagKey<T>... values) {
    TagAppender<T> appender = self();
    for (TagKey<T> value : values) {
      appender.addOptionalTag(value);
    }
    return appender;
  }

  /** 一次添加多个可选标签引用。 */
  @SuppressWarnings("unchecked")
  default TagAppender<T> addOptionalTags(TagKey<T>... values) {
    TagAppender<T> appender = self();
    for (TagKey<T> value : values) {
      appender.addOptionalTag(value);
    }
    return appender;
  }

  /** 添加任意标签条目。 */
  default TagAppender<T> add(TagEntry entry) {
    fabric().getBuilder().add(entry);
    return self();
  }

  /** 添加多个注册键（允许子类型键，避免泛型不变性限制）。 */
  @SuppressWarnings("unchecked")
  default TagAppender<T> addKeys(ResourceKey<? extends T>... keys) {
    for (ResourceKey<? extends T> key : keys) {
      fabric().getBuilder().add(TagEntry.element(key.identifier()));
    }
    return self();
  }

  /** 标记该标签为替换。 */
  default TagAppender<T> replace() {
    return replace(true);
  }

  /** 设置该标签是否替换已有内容。 */
  default TagAppender<T> replace(boolean value) {
    fabric().getBuilder().setReplace(value);
    return self();
  }

  /** 把资源键加入标签的移除列表。 */
  default TagAppender<T> remove(ResourceKey<T> element) {
    fabric().getBuilder().remove(TagEntry.element(element.identifier()));
    return self();
  }

  /** 把多个资源键加入标签的移除列表。 */
  @SuppressWarnings("unchecked")
  default TagAppender<T> remove(ResourceKey<T> first, ResourceKey<T>... rest) {
    remove(first);
    for (ResourceKey<T> element : rest) {
      remove(element);
    }
    return self();
  }

  /** 把标签加入标签的移除列表。 */
  default TagAppender<T> remove(TagKey<T> tag) {
    fabric().getBuilder().removeTag(tag.location());
    return self();
  }

  /** 把多个标签加入标签的移除列表。 */
  @SuppressWarnings("unchecked")
  default TagAppender<T> remove(TagKey<T> first, TagKey<T>... rest) {
    remove(first);
    for (TagKey<T> tag : rest) {
      remove(tag);
    }
    return self();
  }
}
