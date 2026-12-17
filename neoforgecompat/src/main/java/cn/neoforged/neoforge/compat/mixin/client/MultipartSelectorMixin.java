package cn.neoforged.neoforge.compat.mixin.client;

import cn.neoforged.neoforge.client.model.block.BlockStateModelHooks;
import com.mojang.serialization.Codec;
import net.minecraft.client.renderer.block.dispatch.multipart.Selector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 让 multipart 的 apply 支持 NeoForge 的自定义 blockstate 模型类型。 */
@Mixin(Selector.class)
public abstract class MultipartSelectorMixin {
  @Shadow
  @Final
  @Mutable
  private static Codec<Selector> CODEC;

  @Inject(method = "<clinit>", at = @At("TAIL"))
  private static void neocompat$replaceCodec(CallbackInfo callback) {
    CODEC = BlockStateModelHooks.selectorCodec();
  }
}
