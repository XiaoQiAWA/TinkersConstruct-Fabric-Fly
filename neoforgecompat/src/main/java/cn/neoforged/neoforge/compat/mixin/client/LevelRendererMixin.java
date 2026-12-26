package cn.neoforged.neoforge.compat.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import cn.neoforged.neoforge.compat.ClientBlockOutlineCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 兼容层：渲染方块轮廓前调用 {@code ExtractBlockOutlineRenderStateEvent} 注册的自定义渲染器。 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
  @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
  private void neocompat$renderCustomBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                                   LevelRenderState levelRenderState, CallbackInfo ci) {
    BlockOutlineRenderState state = levelRenderState.blockOutlineRenderState;
    if (state != null && ClientBlockOutlineCompat.renderCustom(state, submitNodeCollector, poseStack, levelRenderState)) {
      ci.cancel();
    }
  }
}
