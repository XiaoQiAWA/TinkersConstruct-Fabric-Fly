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
}
