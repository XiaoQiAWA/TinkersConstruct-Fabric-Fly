package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.extensions.IBlockEntityTypeExtension;
import cn.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 让 {@code BlockEntityTypeAddBlocksEvent} 追加的方块在合法性校验中生效。 */
@Mixin(BlockEntityType.class)
public abstract class BlockEntityTypeMixin implements IBlockEntityTypeExtension {
  @Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
  private void neoforgecompat$isValidExtra(BlockState state, CallbackInfoReturnable<Boolean> cir) {
    if (BlockEntityTypeAddBlocksEvent.isValidExtra((BlockEntityType<?>) (Object) this, state)) {
      cir.setReturnValue(true);
    }
  }
}
