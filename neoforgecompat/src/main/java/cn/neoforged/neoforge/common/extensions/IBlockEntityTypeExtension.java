package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

/** 兼容层：注入到 {@link BlockEntityType} 的 NeoForge 扩展。 */
public interface IBlockEntityTypeExtension {
  /** 该方块实体类型接受的全部方块。 */
  default Set<Block> getValidBlocks() {
    return ((BlockEntityType<?>) this).validBlocks;
  }
}
