package slimeknights.mantle.fabric.extensions;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.ItemAbility;

import javax.annotation.Nullable;

/** 注入到 {@link net.minecraft.world.level.block.Block} 的工具改造接口。 */
public interface IBlockExtension {
  @Nullable
  default BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility toolAction, boolean simulate) {
    return null;
  }
}
