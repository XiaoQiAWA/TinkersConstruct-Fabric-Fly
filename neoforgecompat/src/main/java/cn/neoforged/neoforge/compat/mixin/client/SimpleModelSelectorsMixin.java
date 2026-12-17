package cn.neoforged.neoforge.compat.mixin.client;

import cn.neoforged.neoforge.client.model.block.BlockStateModelHooks;
import com.mojang.serialization.Codec;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 让 variants 内的模型支持 NeoForge 的自定义 blockstate 模型类型。 */
@Mixin(BlockStateModelDispatcher.SimpleModelSelectors.class)
public abstract class SimpleModelSelectorsMixin {
  @Shadow
  @Final
  @Mutable
  private static Codec<BlockStateModelDispatcher.SimpleModelSelectors> CODEC;

  @Inject(method = "<clinit>", at = @At("TAIL"))
  private static void neocompat$replaceCodec(CallbackInfo callback) {
    CODEC = BlockStateModelHooks.simpleModelSelectorsCodec();
  }
}
