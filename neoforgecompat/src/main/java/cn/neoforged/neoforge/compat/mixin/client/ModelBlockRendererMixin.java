package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.client.model.ContextualBlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * 在区块构建时把位置上下文传给支持上下文的方块模型。
 *
 * <p>原版只提供 {@code collectParts(RandomSource, List)}，而 NeoForge 的模型
 * （例如按方块位置替换纹理的模型）需要位置信息。</p>
 */
@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
  @Redirect(
      method = "tesselateBlock",
      at = @At(value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;collectParts(Lnet/minecraft/util/RandomSource;Ljava/util/List;)V")
  )
  private void neoforgecompat$collectPartsWithContext(BlockStateModel model, RandomSource random,
                                                      List<BlockStateModelPart> output,
                                                      BlockQuadOutput quadOutput, float x, float y, float z,
                                                      BlockAndTintGetter level, BlockPos pos, BlockState state,
                                                      BlockStateModel originalModel, long seed) {
    if (model instanceof ContextualBlockStateModel contextual) {
      contextual.collectParts(level, pos, state, random, output);
    } else {
      model.collectParts(random, output);
    }
  }

  /** 方块面片提交前叠加烘焙时记录的 {@code ExtraFaceData} 颜色。 */
  @Redirect(
      method = "putQuadWithTint",
      at = @At(value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/block/BlockQuadOutput;put(FFFLnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V"))
  private void neoforgecompat$applyQuadColor(BlockQuadOutput output, float x, float y, float z,
                                             net.minecraft.client.resources.model.geometry.BakedQuad quad,
                                             com.mojang.blaze3d.vertex.QuadInstance instance) {
    int faceColor = cn.neoforged.neoforge.client.model.FaceDataStore.quadColor(quad);
    if (faceColor != cn.neoforged.neoforge.client.model.FaceDataStore.WHITE) {
      int tint = instance.getColor();
      if (tint == -1) {
        instance.setColor(faceColor);
      } else {
        int a = ((tint >>> 24) & 0xFF) * ((faceColor >>> 24) & 0xFF) / 255;
        int r = ((tint >> 16) & 0xFF) * ((faceColor >> 16) & 0xFF) / 255;
        int g = ((tint >> 8) & 0xFF) * ((faceColor >> 8) & 0xFF) / 255;
        int b = (tint & 0xFF) * (faceColor & 0xFF) / 255;
        instance.setColor((a << 24) | (r << 16) | (g << 8) | b);
      }
    }
    output.put(x, y, z, quad, instance);
  }
}
