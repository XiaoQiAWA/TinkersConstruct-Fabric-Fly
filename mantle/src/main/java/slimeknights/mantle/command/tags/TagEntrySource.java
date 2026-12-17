package slimeknights.mantle.command.tags;

import net.minecraft.tags.TagEntry;

/**
 * 标签条目及其来源。对应 NeoForge 给 {@code TagLoader.EntryWithSource}
 * 增加的 {@code remove} 标记，原版记录没有该字段。
 */
public record TagEntrySource(TagEntry entry, String source, boolean remove) {
}
