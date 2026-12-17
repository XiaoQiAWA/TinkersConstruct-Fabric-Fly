package slimeknights.mantle.command.tags;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.tags.TagEntry;

import java.util.List;

/**
 * NeoForge 扩展版标签文件格式：在原版 {@code values}/{@code replace} 之外，
 * 额外支持 {@code remove} 列表。原版 26.4 的 {@code TagFile} 没有该字段，
 * 因此在 Fabric 移植中由本记录承担读写。
 */
public record TagFileCompat(List<TagEntry> entries, boolean replace, List<TagEntry> remove) {
  public static final Codec<TagFileCompat> CODEC = RecordCodecBuilder.create(instance -> instance.group(
      TagEntry.CODEC.listOf().fieldOf("values").forGetter(TagFileCompat::entries),
      Codec.BOOL.optionalFieldOf("replace", false).forGetter(TagFileCompat::replace),
      TagEntry.CODEC.listOf().optionalFieldOf("remove", List.of()).forGetter(TagFileCompat::remove)
  ).apply(instance, TagFileCompat::new));
}
