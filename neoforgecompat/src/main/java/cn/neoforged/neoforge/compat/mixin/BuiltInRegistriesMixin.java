package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在原版注册表冻结前广播 NeoForge 的注册事件。
 *
 * <p>Fabric 把注册表构建推迟到模组初始化之后，因此第二次 {@code bootStrap} 调用才是真正的冻结时机。</p>
 */
@Mixin(BuiltInRegistries.class)
public class BuiltInRegistriesMixin {
  @Inject(method = "bootStrap", at = @At("HEAD"))
  private static void neoforgecompat$beforeFreeze(CallbackInfo callback) {
    NeoForgeRegistrationBridge.flushAfterModInit(BuiltInRegistries.REGISTRY);
  }
}
