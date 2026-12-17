package cn.neoforged.neoforge.client.model;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 兼容层：带位置上下文的方块状态模型。
 *
 * <p>原版 {@link BlockStateModel#collectParts(RandomSource, List)} 无法获知方块位置，
 * 而 NeoForge 的模型（例如变体重复纹理）需要按位置取数据。兼容层在区块构建时
 * 检测到此接口后改用带上下文的调用。</p>
 */
public interface ContextualBlockStateModel extends BlockStateModel {
  /** 带位置上下文收集模型面片。 */
  void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
                    List<BlockStateModelPart> output);

  /** 带位置上下文的几何缓存键。 */
  default Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
    return this;
  }

  /** 带位置上下文的粒子材质。 */
  default Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
    return particleMaterial();
  }

  /** 带位置上下文的材质标记。 */
  default int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
    return materialFlags();
  }

  @Override
  default void collectParts(RandomSource random, List<BlockStateModelPart> output) {
  }
}
