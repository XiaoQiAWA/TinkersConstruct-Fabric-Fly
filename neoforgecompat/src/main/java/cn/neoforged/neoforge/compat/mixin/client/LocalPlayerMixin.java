package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import cn.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 移动输入更新后广播 {@code MovementInputUpdateEvent}（用于使用物品时的移速修正）。 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
  @Inject(
    method = "aiStep",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
  private void neocompat$fireMovementInput(CallbackInfo ci) {
    LocalPlayer self = (LocalPlayer) (Object) this;
    NeoForgeRegistrationBridge.post(new MovementInputUpdateEvent(self, self.input));
  }
}
