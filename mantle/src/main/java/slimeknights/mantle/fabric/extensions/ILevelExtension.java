package slimeknights.mantle.fabric.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.capabilities.BlockCapability;

import javax.annotation.Nullable;

/** 注入到 {@link Level} 的能力查询接口。 */
public interface ILevelExtension {
  @Nullable
  default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, C context) {
    return capability.getCapability((Level) this, pos, null, null, context);
  }

  @Nullable
  default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, @Nullable BlockState state,
                                 @Nullable BlockEntity blockEntity, C context) {
    return capability.getCapability((Level) this, pos, state, blockEntity, context);
  }

  @Nullable
  default <T> T getCapability(BlockCapability<T, Void> capability, BlockPos pos) {
    return capability.getCapability((Level) this, pos, null, null, null);
  }

  @Nullable
  default <T> T getCapability(BlockCapability<T, Void> capability, BlockPos pos, @Nullable BlockState state,
                              @Nullable BlockEntity blockEntity) {
    return capability.getCapability((Level) this, pos, state, blockEntity, null);
  }
}
