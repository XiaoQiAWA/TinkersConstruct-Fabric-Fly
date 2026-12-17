package cn.neoforged.neoforge.client.fluid;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import cn.neoforged.neoforge.fluids.FluidStack;

/** NeoForge 兼容层：液体着色来源。 */
public interface FluidTintSource extends BlockTintSource {
  int color(FluidState state);

  default int colorInWorld(FluidState fluidState, BlockState blockState, BlockAndTintGetter level, BlockPos pos) {
    return color(fluidState);
  }

  default int colorAsStack(FluidStack stack) {
    return color(stack.getFluid().defaultFluidState());
  }

  @Override
  default int color(BlockState state) {
    return color(state.getFluidState());
  }

  @Override
  default int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
    return colorInWorld(state.getFluidState(), state, level, pos);
  }
}
