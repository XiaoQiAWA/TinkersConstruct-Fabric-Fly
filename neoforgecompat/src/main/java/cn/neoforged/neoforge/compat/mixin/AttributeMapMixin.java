package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容层：属性表缺失某个属性时回退到该属性的注册默认值。
 *
 * <p>NeoForge 的属性是全局可用的；原版实体的属性提供器只包含构造时登记过的属性，
 * 若某个实体在 {@code EntityAttributeModificationEvent} 生效前就建好了属性表，
 * 读取这些属性会直接抛 {@code IllegalArgumentException}，进而让整个事件分发失败。
 * 这里按注册默认值兜底，保证 NeoForge 侧的事件监听器不会因此中断。</p>
 *
 * <p>实体类型没有登记属性表时原版会把 {@code supplier} 置为 {@code null}，
 * 此时查询任何属性都按默认值处理，避免构造实体时直接空指针。</p>
 */
@Mixin(AttributeMap.class)
public abstract class AttributeMapMixin {
  @Shadow
  @Final
  private AttributeSupplier supplier;

  @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
  private void neocompat$defaultValueForMissingAttribute(Holder<Attribute> attribute,
                                                         CallbackInfoReturnable<Double> cir) {
    AttributeMap self = (AttributeMap) (Object) this;
    if (this.supplier == null || !self.hasAttribute(attribute)) {
      cir.setReturnValue(attribute.value().getDefaultValue());
    }
  }
}
