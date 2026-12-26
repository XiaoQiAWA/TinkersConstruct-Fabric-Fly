package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.compat.StandaloneModelCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/** 兼容层：模型依赖发现阶段广播 {@code ModelEvent.RegisterStandalone} 并加入独立模型依赖。 */
@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
  @Inject(
    method = "discoverModelDependencies",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelDiscovery;resolve()Ljava/util/Map;"))
  private static void neocompat$addStandaloneModels(Map<Identifier, UnbakedModel> allModels,
                                                    BlockStateModelLoader.LoadedModels blockStateModels,
                                                    ClientItemInfoLoader.LoadedClientInfos itemInfos,
                                                    CallbackInfoReturnable<?> cir,
                                                    @Local ModelDiscovery result) {
    StandaloneModelCompat.collectAndAddRoots(result);
  }
}
