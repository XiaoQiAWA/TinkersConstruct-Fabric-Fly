package cn.neoforged.neoforge.compat.mixin.client;

import com.mojang.blaze3d.pipeline.PipelineCache;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import cn.neoforged.neoforge.compat.RenderPipelineManagerCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** 把模组注册的动态渲染管线追加到原版的着色器预编译列表。 */
@Mixin(RenderPipelines.class)
public abstract class RenderPipelinesMixin {
  @Inject(method = "dynamicPipelinesToPrecompile", at = @At("RETURN"), cancellable = true)
  private static void neocompat$appendDynamicPipelines(ShaderManager.PipelineCompilationContext context,
                                                       CallbackInfoReturnable<Stream<PipelineCache.Key>> cir) {
    List<PipelineCache.Key> extra = new ArrayList<>();
    RenderPipelineManagerCompat.appendDynamicPipelines(extra, context);
    if (!extra.isEmpty()) {
      cir.setReturnValue(Stream.concat(cir.getReturnValue(), extra.stream()));
    }
  }
}
