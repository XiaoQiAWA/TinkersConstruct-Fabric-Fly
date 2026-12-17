package cn.neoforged.neoforge.compat.mixin.client;

import cn.neoforged.neoforge.client.SkullModelCompat;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 让 {@code SkullBlockRenderer} 支持模组注册的自定义头颅模型。 */
@Mixin(SkullBlockRenderer.class)
public class SkullBlockRendererMixin {
  @Inject(method = "createModel", at = @At("HEAD"), cancellable = true)
  private static void neocompat$createModel(EntityModelSet modelSet, SkullBlock.Type type,
                                            CallbackInfoReturnable<SkullModelBase> callback) {
    SkullModelBase model = SkullModelCompat.create(type, modelSet);
    if (model != null) {
      callback.setReturnValue(model);
    }
  }
}
