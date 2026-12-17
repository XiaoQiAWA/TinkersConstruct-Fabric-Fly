package cn.neoforged.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;

/**
 * 兼容层：NeoForge 的自定义屏幕特效渲染器。
 *
 * <p>用于替换原版的方块/液体/火焰屏幕覆盖层。</p>
 */
public interface CustomBlockScreenEffectRenderer {
  /** 不渲染任何内容并阻止原版渲染。 */
  CustomBlockScreenEffectRenderer NO_OP = (_, _, _, _, _, _, _) -> true;

  /**
   * 提交屏幕特效覆盖层。
   *
   * @return true 表示阻止原版渲染
   */
  boolean submit(PlayerRenderState playerRenderState, CameraRenderState cameraRenderState,
                 SubmitNodeCollector submitNodeCollector, PoseStack poseStack, SpriteGetter sprites,
                 float partialTicks, boolean hideGui);
}
