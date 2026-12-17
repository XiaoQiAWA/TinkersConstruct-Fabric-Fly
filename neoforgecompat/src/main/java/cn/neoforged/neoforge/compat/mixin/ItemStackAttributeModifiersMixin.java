package cn.neoforged.neoforge.compat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 兼容层：让物品栈回退到物品自身的默认属性修饰符。
 *
 * <p>NeoForge 补丁把 {@code Item#getDefaultAttributeModifiers(ItemStack)} 接入了物品栈的属性读取路径；
 * 原版 26.4 的 {@link ItemStack#forEachModifier} 只读取 {@code minecraft:attribute_modifiers} 组件，
 * 因此这里在没有该组件时用物品提供的默认值替换。</p>
 */
@Mixin(ItemStack.class)
public abstract class ItemStackAttributeModifiersMixin {
  private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("neoforgecompat");
  private static boolean loggedDefaultModifiers;

  @ModifyExpressionValue(
    method = {
      "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V",
      "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
    },
    at = @At(value = "INVOKE",
      target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
  private Object neocompat$applyDefaultAttributeModifiers(Object original) {
    ItemStack self = (ItemStack) (Object) this;
    // 组件显式配置了修饰符时以组件为准；原版物品默认带一个空的属性组件，空组件也要回退
    ItemAttributeModifiers component = self.get(DataComponents.ATTRIBUTE_MODIFIERS);
    if (component != null && !component.modifiers().isEmpty()) {
      return original;
    }
    if (self.getItem() instanceof IItemExtension extension) {
      ItemAttributeModifiers defaults = extension.getDefaultAttributeModifiers(self);
      if (!defaults.modifiers().isEmpty()) {
        if (!loggedDefaultModifiers) {
          loggedDefaultModifiers = true;
          LOGGER.info("[neocompat] applied item default attribute modifiers for {}", self.getItem());
        }
        return defaults;
      }
    }
    return original;
  }
}
