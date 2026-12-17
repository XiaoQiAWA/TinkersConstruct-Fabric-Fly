package slimeknights.mantle.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import cn.neoforged.neoforge.common.data.BlockTagsProvider;
import slimeknights.mantle.registration.object.BlockItemTagKey;

import java.util.concurrent.CompletableFuture;

/** Native block tag provider supporting paired block/item tag keys. */
public abstract class BlockTagProviderExtension extends BlockTagsProvider {
  public BlockTagProviderExtension(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, String modId) { super(output,lookup,modId); }
  @Override protected BlockItemTagAppender tag(TagKey<Block> tag) { return new BlockItemTagAppender(getOrCreateRawBuilder(tag)); }
  protected BlockItemTagAppender tag(BlockItemTagKey tag) { return tag(tag.block()); }

  public static class BlockItemTagAppender implements TagAppender<Block> {
    private final TagBuilder builder;
    protected BlockItemTagAppender(TagBuilder builder) { this.builder=builder; }
    public BlockItemTagAppender addTag(BlockItemTagKey tag) { return addTag(tag.block()); }
    public BlockItemTagAppender addTags(BlockItemTagKey... tags) { for (var tag : tags) addTag(tag); return this; }
    @SafeVarargs
    public final BlockItemTagAppender addTags(TagKey<Block>... tags) {
      for (TagKey<Block> tag : tags) {
        addTag(tag);
      }
      return this;
    }
    public BlockItemTagAppender add(Block... blocks) {
      for (Block block : blocks) {
        add(block.builtInRegistryHolder().key());
      }
      return this;
    }
    public BlockItemTagAppender addOptional(Block block) { return addOptional(block.builtInRegistryHolder().key()); }
    @Override public BlockItemTagAppender add(ResourceKey<Block> block) { builder.addElement(block.identifier()); return this; }
    @Override public BlockItemTagAppender addOptional(ResourceKey<Block> block) { builder.addOptionalElement(block.identifier()); return this; }
    @Override public BlockItemTagAppender addTag(TagKey<Block> tag) { builder.addTag(tag.location()); return this; }
    @Override public BlockItemTagAppender addOptionalTag(TagKey<Block> tag) { builder.addOptionalTag(tag.location()); return this; }
    public BlockItemTagAppender add(TagEntry entry) { builder.add(entry); return this; }
    public BlockItemTagAppender replace(boolean replace) { builder.setReplace(replace); return this; }
    public BlockItemTagAppender remove(Block first, Block... blocks) {
      remove(first.builtInRegistryHolder().key());
      for (Block block : blocks) {
        remove(block.builtInRegistryHolder().key());
      }
      return this;
    }
    public BlockItemTagAppender remove(ResourceKey<Block> block) { removeId(block.identifier()); return this; }
    public BlockItemTagAppender remove(TagKey<Block> tag) { removeId(tag.location()); return this; }

    /** 从构建器中移除引用了给定 id 的条目。 */
    private void removeId(Identifier id) {
      builder.entries.removeIf(entry -> references(entry, id));
    }

    private static boolean references(TagEntry entry, Identifier id) {
      boolean[] found = {false};
      entry.visitRequiredDependencies(dep -> {
        if (dep.equals(id)) {
          found[0] = true;
        }
      });
      entry.visitOptionalDependencies(dep -> {
        if (dep.equals(id)) {
          found[0] = true;
        }
      });
      return found[0];
    }
  }
}
