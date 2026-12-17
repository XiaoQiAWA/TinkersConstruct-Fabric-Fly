package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import cn.neoforged.neoforge.common.extensions.ISlotExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 让 {@code Slot#setBackground} 设置的图标在渲染时生效。 */
@Mixin(Slot.class)
public abstract class SlotMixin implements ISlotExtension {
  @Inject(method = "getNoItemIcon", at = @At("HEAD"), cancellable = true)
  private void neoforgecompat$useBackground(CallbackInfoReturnable<Identifier> cir) {
    Identifier background = ISlotExtension.backgroundOf((Slot) (Object) this);
    if (background != null) {
      cir.setReturnValue(background);
    }
  }
}
