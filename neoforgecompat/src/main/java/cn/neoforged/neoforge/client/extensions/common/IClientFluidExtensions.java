package cn.neoforged.neoforge.client.extensions.common;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector4f;

import javax.annotation.Nullable;

/** NeoForge 兼容层：液体的客户端扩展（贴图、雾效、镜头覆盖）。 */
public interface IClientFluidExtensions {
  IClientFluidExtensions DEFAULT = new IClientFluidExtensions() {
  };

  static IClientFluidExtensions of(FluidState state) {
    return of(state.getType());
  }

  static IClientFluidExtensions of(Fluid fluid) {
    return ClientExtensionsManager.fluid(fluid);
  }

  @Nullable
  default Identifier getRenderOverlayTexture(Minecraft minecraft) {
    return null;
  }

  default void extractOverlay(Minecraft minecraft, LocalPlayer player, PlayerRenderState playerRenderState, BlockPos eyePos,
                              float brightness) {
    if (getRenderOverlayTexture(minecraft) != null) {
      int color = ARGB.colorFromFloat(0.1F, brightness, brightness, brightness);
      playerRenderState.waterOverlay = new PlayerRenderState.WaterOverlay(color, -player.getYRot() / 64.0F,
          player.getXRot() / 64.0F);
    }
  }

  default void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount,
                              Vector4f fluidFogColor) {
  }

  default void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick,
                               FogData fogData) {
  }
}
