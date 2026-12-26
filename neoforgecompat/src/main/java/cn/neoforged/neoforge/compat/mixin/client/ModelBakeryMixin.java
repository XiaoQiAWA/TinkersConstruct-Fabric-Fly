package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import cn.neoforged.neoforge.compat.StandaloneModelCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** 兼容层：模型烘焙阶段用同一个烘焙器烘焙已注册的独立模型。 */
@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
  @Inject(
    method = "bakeModels",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/util/thread/ParallelMapTransform;schedule(Ljava/util/Map;Ljava/util/function/BiFunction;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;", ordinal = 0))
  private void neocompat$bakeStandaloneModels(MaterialBaker materials, Executor taskExecutor,
                                               CallbackInfoReturnable<CompletableFuture<ModelBakery.BakingResult>> cir,
                                               @Local ModelBakery.ModelBakerImpl baker) {
    StandaloneModelCompat.bake(baker);
  }
}
