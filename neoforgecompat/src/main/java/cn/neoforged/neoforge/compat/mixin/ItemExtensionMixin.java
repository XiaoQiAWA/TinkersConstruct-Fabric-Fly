package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAssets;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 兼容层：运行期把 {@link IItemExtension} 挂到 {@link Item} 上（Loom 注入只在编译期生效）。
 *
 * <p>同时把与其他模组注入接口同名的默认方法固化成类级实现。
 * JVM 在类本身没有实现、又同时继承两个互不相关接口的同签名默认方法时，会在调用点抛
 * {@code IncompatibleClassChangeError: Conflicting default methods}（例如 Sophisticated Core
 * 会把自己的接口注入到 {@code Item} 与 {@code ItemStack}）。类方法的优先级最高，
 * 因此这里直接提供具体实现，从根源上消除这类冲突；子类（匠魂的可改造物品等）覆写仍然优先。</p>
 */
@Mixin(Item.class)
public abstract class ItemExtensionMixin implements IItemExtension {
  /** 与 NeoForge 默认一致：物品默认不处理右键方块的前置逻辑。 */
  @Override
  public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
    return InteractionResult.PASS;
  }

  /** 与 NeoForge 默认一致：只有物品栈本身发生变化时才重置切换动画。 */
  @Override
  public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
    return oldStack != newStack;
  }

  /**
   * 金质装备视为猪灵中立。
   *
   * <p>NeoForge 的默认实现是 {@code false}，但其他模组（Sophisticated Core）用金质装备判定，
   * 这里取两者并集：子类覆写优先，未覆写时按金质装备判定，保持所有模组行为一致。</p>
   */
  @Override
  public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
    Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
    return equippable != null && equippable.assetId().map(EquipmentAssets.GOLD::equals).orElse(false);
  }
}
