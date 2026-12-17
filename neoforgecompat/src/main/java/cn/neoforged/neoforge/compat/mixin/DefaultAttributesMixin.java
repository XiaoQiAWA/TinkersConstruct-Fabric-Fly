package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import cn.neoforged.neoforge.common.AttributeSupplierCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让 {@code EntityAttributeModificationEvent} 添加的属性真正出现在实体上。
 *
 * <p>Fabric 没有等价的钩子，因此在原版返回默认属性表后合并兼容层收集的附加属性。</p>
 */
@Mixin(DefaultAttributes.class)
public class DefaultAttributesMixin {
  @Inject(method = "getSupplier", at = @At("RETURN"), cancellable = true)
  private static void neoforgecompat$addExtraAttributes(EntityType<? extends LivingEntity> type,
                                                        CallbackInfoReturnable<AttributeSupplier> callback) {
    AttributeSupplier base = callback.getReturnValue();
    if (base != null) {
      callback.setReturnValue(AttributeSupplierCompat.get(type, base));
    }
  }
}
