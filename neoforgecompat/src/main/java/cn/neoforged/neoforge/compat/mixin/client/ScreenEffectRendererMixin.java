package cn.neoforged.neoforge.compat.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import cn.neoforged.neoforge.client.CustomBlockScreenEffectRenderer;
import cn.neoforged.neoforge.client.extensions.IPlayerRenderStateExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 让 NeoForge 的自定义方块/液体/火焰屏幕覆盖层在屏幕特效渲染时生效。 */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
  @Shadow
  @Final
  private SpriteGetter sprites;

  @Inject(method = "submit", at = @At("HEAD"))
  private void neocompat$submitCustomOverlays(float partialTicks, SubmitNodeCollector submitNodeCollector,
                                              PlayerRenderState playerRenderState,
                                              CameraRenderState cameraRenderState, boolean hideGui,
                                              CallbackInfo ci) {
    var avatar = playerRenderState.avatarRenderState;
    if (cameraRenderState.entityRenderState.isSleeping || !playerRenderState.hasPlayer || avatar == null) {
      return;
    }
    PoseStack poseStack = new PoseStack();
    // 方块覆盖层
    CustomBlockScreenEffectRenderer blockRenderer = IPlayerRenderStateExtension.customBlockOverlayOf(playerRenderState);
    if (blockRenderer != null && blockRenderer.submit(playerRenderState, cameraRenderState, submitNodeCollector,
        poseStack, this.sprites, partialTicks, hideGui)) {
      // 阻止原版方块覆盖层继续渲染
      playerRenderState.blockOverlay = null;
    }
    if (cameraRenderState.isFirstPerson && !avatar.isSpectator) {
      // 液体覆盖层
      CustomBlockScreenEffectRenderer fluidRenderer = IPlayerRenderStateExtension.customFluidOverlayOf(playerRenderState);
      if (fluidRenderer != null && fluidRenderer.submit(playerRenderState, cameraRenderState, submitNodeCollector,
          poseStack, this.sprites, partialTicks, hideGui)) {
        // 阻止原版水面覆盖层继续渲染
        playerRenderState.waterOverlay = null;
      }
      // 火焰覆盖层
      CustomBlockScreenEffectRenderer fireRenderer = IPlayerRenderStateExtension.customFireOverlayOf(playerRenderState);
      if (fireRenderer != null && playerRenderState.isOnFire
          && fireRenderer.submit(playerRenderState, cameraRenderState, submitNodeCollector,
              poseStack, this.sprites, partialTicks, hideGui)) {
        // 阻止原版火焰覆盖层继续渲染
        playerRenderState.isOnFire = false;
      }
    }
  }
}
