package cn.neoforged.neoforge.common.extensions;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;

/** 兼容层：注入到 {@link TagEntry} 的 NeoForge 扩展。 */
public interface ITagEntryExtension {
  /** 该条目是否引用标签而非单个元素。 */
  default boolean isTag() {
    throw new AssertionError("Implemented in TagEntryMixin");
  }

  /** 该条目是否为必需项。 */
  default boolean isRequired() {
    throw new AssertionError("Implemented in TagEntryMixin");
  }

  /** 该条目引用的 id。 */
  default Identifier getId() {
    throw new AssertionError("Implemented in TagEntryMixin");
  }
}
