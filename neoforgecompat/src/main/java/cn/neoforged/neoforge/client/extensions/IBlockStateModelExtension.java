package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 兼容层：注入到 {@link BlockStateModel} 的 NeoForge 扩展。
 *
 * <p>NeoForge 允许模型在收集面片时访问位置上下文；默认实现退回原版行为。</p>
 */
public interface IBlockStateModelExtension {
  default void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
                            List<BlockStateModelPart> output) {
    ((BlockStateModel) this).collectParts(random, output);
  }

  /** 该模型在给定位置使用的材质标记。 */
  default int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
    return 0;
  }
}
