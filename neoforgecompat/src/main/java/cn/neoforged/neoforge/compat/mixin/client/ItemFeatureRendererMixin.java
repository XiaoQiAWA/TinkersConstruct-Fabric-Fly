package cn.neoforged.neoforge.compat.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import cn.neoforged.neoforge.client.model.FaceDataStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 兼容层：把逐面颜色应用到物品渲染。
 *
 * <p>NeoForge 的 {@code BakedQuad} 携带 {@code ExtraFaceData}（含顶点颜色），原版 26.4 的
 * {@link BakedQuad} 没有该字段，颜色只能存在旁表里；这里在提交面片前把颜色叠加到
 * {@link QuadInstance} 上。</p>
 */
@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererMixin {
  @Redirect(
    method = "prepareMainSubmit",
    at = @At(value = "INVOKE",
      target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBakedQuad(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V"))
  private void neocompat$putBakedQuad(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, QuadInstance instance) {
    applyFaceColor(instance, quad);
    consumer.putBakedQuad(pose, quad, instance);
  }

  @Redirect(
    method = "prepareMainSubmit",
    at = @At(value = "INVOKE",
      target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBakedQuadWithGlint(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;)V"))
  private void neocompat$putBakedQuadWithGlint(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, QuadInstance instance,
                                               PoseStack.Pose glintPose) {
    applyFaceColor(instance, quad);
    consumer.putBakedQuadWithGlint(pose, quad, instance, glintPose);
  }

  /** 把烘焙时记录的逐面颜色叠加到当前面片。 */
  private static void applyFaceColor(QuadInstance instance, BakedQuad quad) {
    int faceColor = FaceDataStore.quadColor(quad);
    if (faceColor == FaceDataStore.WHITE) {
      return;
    }
    int tint = instance.getColor();
    instance.setColor(tint == -1 ? faceColor : multiply(tint, faceColor));
  }

  /** 逐通道相乘两个 ARGB 颜色。 */
  private static int multiply(int first, int second) {
    int a = ((first >>> 24) & 0xFF) * ((second >>> 24) & 0xFF) / 255;
    int r = ((first >> 16) & 0xFF) * ((second >> 16) & 0xFF) / 255;
    int g = ((first >> 8) & 0xFF) * ((second >> 8) & 0xFF) / 255;
    int b = (first & 0xFF) * (second & 0xFF) / 255;
    return (a << 24) | (r << 16) | (g << 8) | b;
  }
}
