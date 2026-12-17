package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import cn.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容层：方块状态的活塞推动反应改为询问方块扩展。
 *
 * <p>原版把推动反应固定记录在方块属性里，NeoForge 则允许方块按状态动态返回
 * （例如匠魂的焦黑储罐、晶洞母岩）。这里在返回值处用扩展结果覆盖。</p>
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
  @Inject(method = "getPistonPushReaction", at = @At("RETURN"), cancellable = true)
  private void neocompat$getPistonPushReaction(CallbackInfoReturnable<PushReaction> cir) {
    BlockState state = (BlockState) (Object) this;
    PushReaction reaction = ((IBlockExtension) state.getBlock()).getPistonPushReaction(state);
    if (reaction != null) {
      cir.setReturnValue(reaction);
    }
  }
}
