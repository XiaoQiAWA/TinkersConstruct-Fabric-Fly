package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容层：猪灵中立的护甲判定加入 {@code makesPiglinsNeutral}。
 *
 * <p>原版只认 {@code #minecraft:piglin_safe_armor} 标签，NeoForge 额外允许物品通过
 * {@code makesPiglinsNeutral} 声明中立（匠魂的金质工具/护甲、金磊特性等）。</p>
 */
@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
  @Inject(method = "isWearingSafeArmor", at = @At("HEAD"), cancellable = true)
  private static void neocompat$makesPiglinsNeutral(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
    for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
      ItemStack stack = entity.getItemBySlot(slot);
      if (!stack.isEmpty() && ((IItemExtension) stack.getItem()).makesPiglinsNeutral(stack, entity)) {
        cir.setReturnValue(true);
        return;
      }
    }
  }
}
