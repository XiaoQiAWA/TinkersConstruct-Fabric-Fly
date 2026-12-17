package cn.neoforged.neoforge.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/**
 * 兼容层：原版没有公开的通用液体覆盖层提交方法，
 * 这里复刻 NeoForge 从 {@code ScreenEffectRenderer#submitWater} 中提取出的逻辑。
 */
public final class ScreenEffectRendererCompat {
  private ScreenEffectRendererCompat() {}

  /** 使用指定贴图提交液体屏幕覆盖层。 */
  public static void submitFluid(PlayerRenderState.WaterOverlay waterOverlay, PoseStack poseStack,
                                 SubmitNodeCollector submitNodeCollector, Identifier texture) {
    submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect(texture),
      (pose, builder) -> {
        float uvSize = 4.0F;
        buildQuad(builder, pose.pose(), -1.0F, -1.0F, 1.0F, 1.0F, -0.5F,
          waterOverlay.uOffset() + uvSize, waterOverlay.vOffset() + uvSize,
          waterOverlay.uOffset(), waterOverlay.vOffset(), waterOverlay.color());
      });
  }

  private static void buildQuad(VertexConsumer builder, Matrix4f pose,
                                float x0, float y0, float x1, float y1, float z,
                                float u0, float v0, float u1, float v1, int color) {
    builder.addVertex(pose, x0, y0, z).setUv(u0, v0).setColor(color);
    builder.addVertex(pose, x1, y0, z).setUv(u1, v0).setColor(color);
    builder.addVertex(pose, x1, y1, z).setUv(u1, v1).setColor(color);
    builder.addVertex(pose, x0, y1, z).setUv(u0, v1).setColor(color);
  }
}
