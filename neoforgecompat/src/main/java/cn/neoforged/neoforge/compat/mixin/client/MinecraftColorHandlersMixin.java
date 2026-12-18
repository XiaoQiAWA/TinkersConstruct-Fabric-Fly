package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.Minecraft;
import cn.neoforged.neoforge.compat.ClientColorHandlersCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在客户端构造完成时广播方块染色事件。
 *
 * <p>{@code BlockColors} 只在 {@link Minecraft} 构造中创建，兼容层的注册表冻结回调早于它，
 * 因此必须在构造结束时补发一次，否则模组注册的染色源永远不会生效。</p>
 */
@Mixin(Minecraft.class)
public class MinecraftColorHandlersMixin {
  @Inject(method = "<init>", at = @At("RETURN"))
  private void neoforgecompat$registerBlockTintSources(CallbackInfo callback) {
    ClientColorHandlersCompat.postIfNeeded((Minecraft) (Object) this);
  }
}
