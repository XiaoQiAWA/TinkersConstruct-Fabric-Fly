package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在原版注册表冻结前注入，模拟 NeoForge 的 {@code RegisterEvent} 时机。
 *
 * <p>原版 {@code BuiltinRegistryBuilder#bootStrap} 先在 {@code createContents} 中填充内容，
 * 随后立刻冻结；因此在 {@code createContents} 结束时写入模组内容即可安全注册。</p>
 */
@Mixin(BuiltinRegistryBuilder.class)
public abstract class BuiltinRegistryBuilderMixin {
  @Shadow
  @Final
  private WritableRegistry<WritableRegistry<?>> registry;

  @Inject(method = "createContents", at = @At("TAIL"))
  private void neoforgecompat$flushDeferredRegisters(CallbackInfo ci) {
    NeoForgeRegistrationBridge.flushBeforeFreeze(this.registry);
  }
}
