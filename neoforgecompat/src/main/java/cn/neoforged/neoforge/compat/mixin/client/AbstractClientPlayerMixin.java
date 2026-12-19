package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import cn.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** FOV 修正计算完成后广播 {@code ComputeFovModifierEvent}（用于缩放类工具修饰器）。 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
  @Redirect(
    method = "getFieldOfViewModifier(ZF)F",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
  private float neocompat$fireComputeFov(float fovScale, float start, float modifier) {
    ComputeFovModifierEvent event = new ComputeFovModifierEvent((Player) (Object) this, modifier, fovScale);
    NeoForgeRegistrationBridge.post(event);
    return event.getNewFovModifier();
  }
}
