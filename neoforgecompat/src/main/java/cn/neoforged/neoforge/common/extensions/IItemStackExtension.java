package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.AABB;
import cn.neoforged.neoforge.common.ItemAbility;

/** 兼容层：注入到 {@link ItemStack} 的 NeoForge 扩展。 */
public interface IItemStackExtension {
  /** 物品属性修饰符（含组件提供的部分），并广播 {@code ItemAttributeModifierEvent} 允许外部修改。 */
  default ItemAttributeModifiers getAttributeModifiers() {
    ItemStack stack = (ItemStack) this;
    ItemAttributeModifiers defaultModifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
    if (defaultModifiers.modifiers().isEmpty() && stack.getItem() instanceof IItemExtension extension) {
      defaultModifiers = extension.getDefaultAttributeModifiers(stack);
    }
    cn.neoforged.neoforge.event.ItemAttributeModifierEvent event =
        new cn.neoforged.neoforge.event.ItemAttributeModifierEvent(stack, defaultModifiers);
    cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.post(event);
    return event.build();
  }

  /** 横扫攻击命中范围，与原版挥击一致。 */
  default AABB getSweepHitBox(Player player, Entity target) {
    return target.getBoundingBox().inflate(1.0D, 0.25D, 1.0D);
  }

  /** 数据组件补丁是否为空。 */
  default boolean isComponentsPatchEmpty() {
    return ((ItemStack) this).getComponentsPatch().isEmpty();
  }

  /** 物品是否能执行给定能力，移植层暂不模拟工具能力标记。 */
  default boolean canPerformAction(ItemAbility ability) {
    return false;
  }

  /** 该物品栈能否放入给定实体的指定装备槽（等价于 NeoForge 注入到 {@link ItemStack} 的 {@code canEquip}）。 */
  default boolean canEquip(EquipmentSlot slot, LivingEntity entity) {
    return entity.isEquippableInSlot((ItemStack) this, slot);
  }

  private ItemStack self() {
    return (ItemStack) this;
  }

  /** 潜行时是否绕过方块使用（由物品决定）。 */
  default boolean doesSneakBypassUse(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, Player player) {
    return ((IItemExtension) self().getItem()).doesSneakBypassUse(self(), level, pos, player);
  }

  /*
   * 注意：这里刻意不提供 onItemUseFirst / makesPiglinsNeutral / getEnchantmentLevel。
   * 其他模组（例如 Sophisticated Core）会把自己的接口注入到 ItemStack，并声明同名默认方法；
   * 若本接口也声明同签名默认方法，ItemStack 会因“冲突的默认方法”抛 IncompatibleClassChangeError。
   * 这些语义统一由物品级的 {@link IItemExtension} 提供，调用方直接走物品扩展。
   */

  /** 查询该物品栈上的能力。 */
  default <T, C> T getCapability(cn.neoforged.neoforge.capabilities.ItemCapability<T, C> capability, C context) {
    return capability.getCapability(self(), context);
  }

  /** 查询无上下文的物品能力。 */
  default <T> T getCapability(cn.neoforged.neoforge.capabilities.ItemCapability<T, Void> capability) {
    return capability.getCapability(self(), null);
  }
}
