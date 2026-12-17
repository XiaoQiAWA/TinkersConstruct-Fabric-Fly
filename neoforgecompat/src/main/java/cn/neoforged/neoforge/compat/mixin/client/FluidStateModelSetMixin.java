package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/**
 * 烘焙液体模型时广播 {@code RegisterFluidModelsEvent}，让模组补充自定义液体模型。
 *
 * <p>原版只为水和岩浆的静止形态烘焙模型，流动形态以及模组液体的流动形态都会查询到缺失模型。
 * 事件处理完后把流动形态补成对应静止形态的模型，避免渲染时出现缺失贴图。</p>
 */
@Mixin(FluidStateModelSet.class)
public class FluidStateModelSetMixin {
  @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
  private static void neoforgecompat$registerFluidModels(MaterialBaker materials,
                                                         CallbackInfoReturnable<Map<Fluid, FluidModel>> callback) {
    Map<Fluid, FluidModel> models = new HashMap<>(callback.getReturnValue());
    NeoForgeRegistrationBridge.post(new RegisterFluidModelsEvent(models, materials));
    for (Fluid fluid : BuiltInRegistries.FLUID) {
      if (models.containsKey(fluid) || !(fluid instanceof FlowingFluid flowing)) {
        continue;
      }
      Fluid source = flowing.getSource().getType();
      FluidModel sourceModel = source == fluid ? null : models.get(source);
      if (sourceModel != null) {
        models.put(fluid, sourceModel);
      }
    }
    callback.setReturnValue(models);
  }
}
