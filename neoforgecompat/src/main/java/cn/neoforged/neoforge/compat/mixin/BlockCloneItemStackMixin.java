package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

/**
 * 兼容层：创造模式选取方块时走 NeoForge 的五参数 {@code getCloneItemStack}。
 *
 * <p>NeoForge 给方块增加了一个带玩家参数的克隆物品入口，匠魂的储罐、工作台、箱子等
 * 用它把方块实体的数据（液体、材质、颜色）带进选取到的物品里。原版选取只调用三参数的
 * 状态入口，这里在方块没有自定义五参数实现时保持原版结果，有实现时才替换。</p>
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockCloneItemStackMixin {
  @Inject(method = "getCloneItemStack", at = @At("RETURN"), cancellable = true)
  private void neocompat$customCloneItemStack(LevelReader level, BlockPos pos, boolean includeData,
                                              CallbackInfoReturnable<ItemStack> cir) {
    BlockState state = (BlockState) (Object) this;
    Block block = state.getBlock();
    if (neocompat$overridesCloneItemStack(block)) {
      cir.setReturnValue(((IBlockExtension) block).getCloneItemStack(level, pos, state, includeData, null));
    }
  }

  /** 方块是否自己实现了 NeoForge 的五参数选取入口（接口默认实现不算）。 */
  private static boolean neocompat$overridesCloneItemStack(Block block) {
    try {
      Method method = block.getClass().getMethod("getCloneItemStack", LevelReader.class, BlockPos.class,
        BlockState.class, boolean.class, Player.class);
      return !method.getDeclaringClass().isInterface();
    } catch (NoSuchMethodException exception) {
      return false;
    }
  }
}
