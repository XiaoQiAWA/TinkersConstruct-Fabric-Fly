package slimeknights.mantle.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.registration.object.BlockItemTagKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Native item tag provider retaining block-to-item tag copying. */
public abstract class ItemTagProviderExtension extends TagsProvider<Item> {
  private final CompletableFuture<TagLookup<Block>> blockTags;
  private TagLookup<Block> resolvedBlockTags;
  public ItemTagProviderExtension(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
      CompletableFuture<TagLookup<Block>> blockTags, String modId) {
    this(output,lookup,CompletableFuture.completedFuture(TagLookup.empty()),blockTags,modId);
  }
  public ItemTagProviderExtension(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
      CompletableFuture<TagLookup<Item>> parent, CompletableFuture<TagLookup<Block>> blockTags, String modId) {
    super(output,Registries.ITEM,lookup,parent);
    this.blockTags=blockTags;
  }
  @Override protected CompletableFuture<HolderLookup.Provider> createContentsProvider() {
    return blockTags.thenCompose(tags -> { resolvedBlockTags=tags; return super.createContentsProvider(); });
  }
  protected void copy(TagKey<Block> blockTag, TagKey<Item> itemTag) {
    TagBuilder target=getOrCreateRawBuilder(itemTag);
    TagBuilder source=resolvedBlockTags.apply(blockTag).orElseThrow(() -> new IllegalArgumentException("Missing block tag " + blockTag.location()));
    for (TagEntry entry:source.build()) {
      boolean[] required={true};
      entry.build(new TagEntry.Lookup<Block>() {
        @Override public Block element(Identifier id, boolean isRequired) {
          required[0]=isRequired;
          return BuiltInRegistries.BLOCK.get(id).map(holder -> holder.value()).orElse(null);
        }
        @Override public Collection<Block> tag(Identifier id) {
          required[0]=false;
          return resolveTag(id);
        }
      }, block -> {
        Item item=block.asItem();
        if (item!=Items.AIR) {
          Identifier id=BuiltInRegistries.ITEM.getKey(item);
          if (required[0]) { target.addElement(id); } else { target.addOptionalElement(id); }
        }
      });
    }
  }
  protected void copy(BlockItemTagKey tags) { copy(tags.block(),tags.item()); }
  protected void copy(BlockItemTagKey... tags) { for (var pair:tags) { copy(pair); } }

  /** 解析嵌套方块标签中的方块。 */
  private Collection<Block> resolveTag(Identifier tagId) {
    return resolvedBlockTags.apply(TagKey.create(Registries.BLOCK, tagId)).map(builder -> {
      List<Block> blocks=new ArrayList<>();
      for (TagEntry entry:builder.build()) {
        entry.build(new TagEntry.Lookup<Block>() {
          @Override public Block element(Identifier id, boolean isRequired) {
            return BuiltInRegistries.BLOCK.get(id).map(holder -> holder.value()).orElse(null);
          }
          @Override public Collection<Block> tag(Identifier id) { return List.of(); }
        }, blocks::add);
      }
      return blocks;
    }).orElse(List.of());
  }

  @Override protected BlockItemTagAppender tag(TagKey<Item> tag) { return new BlockItemTagAppender(getOrCreateRawBuilder(tag)); }
  protected BlockItemTagAppender tag(BlockItemTagKey tag) { return tag(tag.item()); }

  public static class BlockItemTagAppender implements TagAppender<Item> {
    private final TagBuilder builder;
    protected BlockItemTagAppender(TagBuilder builder) { this.builder = builder; }
    public BlockItemTagAppender addTag(BlockItemTagKey tag) { return addTag(tag.item()); }
    public BlockItemTagAppender addTags(BlockItemTagKey... tags) { for (var tag : tags) addTag(tag); return this; }
    @SafeVarargs
    public final BlockItemTagAppender addTags(TagKey<Item>... tags) {
      for (TagKey<Item> tag : tags) {
        addTag(tag);
      }
      return this;
    }
    public BlockItemTagAppender add(Item... items) {
      for (Item item : items) {
        add(item.builtInRegistryHolder().key());
      }
      return this;
    }
    public BlockItemTagAppender addOptional(Item item) { return addOptional(item.builtInRegistryHolder().key()); }
    @Override public BlockItemTagAppender add(ResourceKey<Item> item) { builder.addElement(item.identifier()); return this; }
    @Override public BlockItemTagAppender addOptional(ResourceKey<Item> item) { builder.addOptionalElement(item.identifier()); return this; }
    @Override public BlockItemTagAppender addTag(TagKey<Item> tag) { builder.addTag(tag.location()); return this; }
    @Override public BlockItemTagAppender addOptionalTag(TagKey<Item> tag) { builder.addOptionalTag(tag.location()); return this; }
    public BlockItemTagAppender add(TagEntry entry) { builder.add(entry); return this; }
    public BlockItemTagAppender replace(boolean replace) { builder.setReplace(replace); return this; }
    public BlockItemTagAppender remove(Item item) { return remove(item.builtInRegistryHolder().key()); }
    public BlockItemTagAppender remove(ResourceKey<Item> item) { removeId(item.identifier()); return this; }
    public BlockItemTagAppender remove(TagKey<Item> tag) { removeId(tag.location()); return this; }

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
