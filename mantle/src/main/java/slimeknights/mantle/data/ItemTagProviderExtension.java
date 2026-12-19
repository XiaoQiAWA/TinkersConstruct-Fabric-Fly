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
      // 与原版 NeoForge 一致：标签引用原样复制到物品标签，避免展开嵌套标签时丢失外部标签内容
      cn.neoforged.neoforge.common.extensions.ITagEntryExtension ext =
        (cn.neoforged.neoforge.common.extensions.ITagEntryExtension) entry;
      if (ext.isTag()) {
        if (ext.isRequired()) {
          target.addTag(ext.getId());
        } else {
          target.addOptionalTag(ext.getId());
        }
        continue;
      }
      Block block = BuiltInRegistries.BLOCK.get(ext.getId()).map(holder -> holder.value()).orElse(null);
      if (block != null) {
        Item item=block.asItem();
        if (item!=Items.AIR) {
          Identifier id=BuiltInRegistries.ITEM.getKey(item);
          if (ext.isRequired()) { target.addElement(id); } else { target.addOptionalElement(id); }
        }
      }
    }
  }
  protected void copy(BlockItemTagKey tags) { copy(tags.block(),tags.item()); }
  protected void copy(BlockItemTagKey... tags) { for (var pair:tags) { copy(pair); } }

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
    public BlockItemTagAppender remove(TagKey<Item> tag) {
      ((net.fabricmc.fabric.api.datagen.v1.provider.FabricTagBuilder) builder).removeTag(tag.location());
      return this;
    }

    /** 记录移除项，由 Fabric 标签写出器生成 {@code fabric:remove} 列表；可移除标签间接引入的元素。 */
    private void removeId(Identifier id) {
      ((net.fabricmc.fabric.api.datagen.v1.provider.FabricTagBuilder) builder).removeElement(id);
    }
  }

}
