package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import cn.neoforged.neoforge.client.gui.VanillaGuiLayers;
import cn.neoforged.neoforge.compat.HudLayerCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 桥接玩家列表 HUD 图层（{@code TAB_LIST}）。 */
@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
  @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
  private void neocompat$tabListPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (HudLayerCompat.firePre(graphics, VanillaGuiLayers.TAB_LIST)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractRenderState", at = @At("TAIL"))
  private void neocompat$tabListPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    HudLayerCompat.firePost(graphics, VanillaGuiLayers.TAB_LIST);
  }
}
