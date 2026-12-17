package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import cn.neoforged.neoforge.registries.DatapackRegistryBake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在注册表冻结时触发数据包注册表的 {@code onBake} 回调。 */
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin {
  @Inject(method = "freeze", at = @At("HEAD"))
  private void neocompat$bake(CallbackInfoReturnable<Registry<?>> cir) {
    MappedRegistry<?> self = (MappedRegistry<?>) (Object) this;
    DatapackRegistryBake.bake((Registry<?>) self, self.key());
  }
}
