package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/**
 * NeoForge 兼容层：战利品表数据生成只校验模组自己的方块。
 *
 * <p>原版 {@code BlockLootSubProvider.run()} 会要求所有已注册方块都有战利品表，
 * NeoForge 通过该扩展把校验范围缩小到 {@link #getKnownBlocks()}。</p>
 */
public interface IBlockLootSubProviderExtension {
  /**
   * 默认只校验原版方块。
   *
   * <p>Fabric 的数据生成会先跑原版战利品表提供器，而原版提供器只包含原版内容；
   * 若默认校验全部方块，任何新增方块的模组都会导致原版提供器失败。</p>
   */
  default Iterable<Block> getKnownBlocks() {
    return BuiltInRegistries.BLOCK.stream()
      .filter(block -> "minecraft".equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace()))
      .toList();
  }
}
