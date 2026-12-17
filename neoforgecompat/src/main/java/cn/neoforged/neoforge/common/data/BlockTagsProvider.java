package cn.neoforged.neoforge.common.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

/** NeoForge 兼容层：方块标签生成器基类。 */
public abstract class BlockTagsProvider extends TagsProvider<Block> {
  protected BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
    super(output, Registries.BLOCK, lookupProvider);
  }

  protected BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              String modId, Object existingFileHelper) {
    this(output, lookupProvider, modId);
  }
}
