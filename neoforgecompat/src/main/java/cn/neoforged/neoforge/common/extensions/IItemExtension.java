package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import cn.neoforged.neoforge.common.ItemAbilities;
import cn.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * NeoForge 兼容层：注入到 {@link Item} 的扩展。
 *
 * <p>只移植了匠魂实际使用的部分，默认实现尽量保持原版行为。</p>
 */
public interface IItemExtension {
  private Item self() {
    return (Item) this;
  }

  /** 该物品作为方块物品放置后调用。 */
  default void onBlockPlacedBy(net.minecraft.world.item.context.BlockPlaceContext context, Level level,
                               net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state,
                               @Nullable Player player, ItemStack stack) {
  }

  /* 使用与交互 */

  default InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
    return InteractionResult.PASS;
  }

  default void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
  }

  default boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
    return false;
  }

  default boolean hasCustomEntity(ItemStack stack) {
    return false;
  }

  @Nullable
  default Entity createEntity(Level level, Entity location, ItemStack stack) {
    return null;
  }

  default boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
    // 与原版工具能力保持一致（对应 NeoForge 的默认实现）
    if (itemAbility == ItemAbilities.SWORD_SWEEP || itemAbility == ItemAbilities.SWORD_DIG) {
      return stack.is(net.minecraft.tags.ItemTags.SWORDS);
    } else if (itemAbility == ItemAbilities.SHOVEL_DOUSE) {
      return stack.is(net.minecraft.tags.ItemTags.DOUSES_CAMPFIRES);
    } else if (itemAbility == ItemAbilities.AXE_DIG) {
      return stack.is(net.minecraft.tags.ItemTags.AXES);
    } else if (itemAbility == ItemAbilities.PICKAXE_DIG) {
      return stack.is(net.minecraft.tags.ItemTags.PICKAXES);
    } else if (itemAbility == ItemAbilities.SHOVEL_DIG) {
      return stack.is(net.minecraft.tags.ItemTags.SHOVELS);
    } else if (itemAbility == ItemAbilities.HOE_DIG) {
      return stack.is(net.minecraft.tags.ItemTags.HOES);
    }
    return switch (stack.typeHolder().value()) {
      case net.minecraft.world.item.BrushItem ignored -> ItemAbilities.DEFAULT_BRUSH_ACTIONS.contains(itemAbility);
      case net.minecraft.world.item.FireChargeItem ignored -> ItemAbilities.DEFAULT_FIRECHARGE_ACTIONS.contains(itemAbility);
      case net.minecraft.world.item.FishingRodItem ignored -> ItemAbilities.DEFAULT_FISHING_ROD_ACTIONS.contains(itemAbility);
      case net.minecraft.world.item.FlintAndSteelItem ignored -> ItemAbilities.DEFAULT_FLINT_ACTIONS.contains(itemAbility);
      case net.minecraft.world.item.ShearsItem ignored -> ItemAbilities.DEFAULT_SHEARS_ACTIONS.contains(itemAbility);
      case net.minecraft.world.item.SpyglassItem ignored -> ItemAbilities.DEFAULT_SPYGLASS_ACTIONS.contains(itemAbility);
      case net.minecraft.world.item.TridentItem ignored -> ItemAbilities.DEFAULT_TRIDENT_ACTIONS.contains(itemAbility);
      default -> false;
    };
  }

  @Nullable
  default EquipmentSlot getEquipmentSlot(ItemStack stack) {
    return null;
  }

  /* 耐久 */

  default int getDamage(ItemStack stack) {
    return Math.clamp(stack.getOrDefault(DataComponents.DAMAGE, 0), 0, stack.getMaxDamage());
  }

  default int getMaxDamage(ItemStack stack) {
    return stack.getOrDefault(DataComponents.MAX_DAMAGE, 0);
  }

  default boolean isDamaged(ItemStack stack) {
    return stack.getDamageValue() > 0;
  }

  default void setDamage(ItemStack stack, int damage) {
    stack.set(DataComponents.DAMAGE, Math.clamp(damage, 0, stack.getMaxDamage()));
  }

  default <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<ItemStack> onBroken) {
    return amount;
  }

  default boolean isInfinite(ItemStack stack, ItemStack bow, LivingEntity shooter) {
    return false;
  }

  default int getMaxStackSize(ItemStack stack) {
    return stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
  }

  /* 附魔 */

  default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
    return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack);
  }

  default int getEnchantmentLevel(ItemInstance stack, Holder<Enchantment> enchantment) {
    if (stack instanceof ItemStack itemStack) {
      return itemStack.getEnchantments().getLevel(enchantment);
    }
    return 0;
  }

  default ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
    return stack.getEnchantments();
  }

  default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
    return ItemAttributeModifiers.EMPTY;
  }

  /* 其他行为 */

  default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
    return oldStack != newStack;
  }

  default boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
    if (!newStack.is(oldStack.getItem())) {
      return true;
    }
    if (!newStack.isDamageableItem() || !oldStack.isDamageableItem()) {
      return !ItemStack.isSameItemSameComponents(newStack, oldStack);
    }
    DataComponentMap newComponents = newStack.getComponents();
    DataComponentMap oldComponents = oldStack.getComponents();
    if (newComponents.isEmpty() || oldComponents.isEmpty()) {
      return !(newComponents.isEmpty() && oldComponents.isEmpty());
    }
    Set<DataComponentType<?>> newKeys = new HashSet<>(newComponents.keySet());
    newKeys.remove(DataComponents.DAMAGE);
    Set<DataComponentType<?>> oldKeys = new HashSet<>(oldComponents.keySet());
    oldKeys.remove(DataComponents.DAMAGE);
    return !newKeys.equals(oldKeys);
  }

  default boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
    if (oldStack == newStack) {
      return true;
    }
    return !oldStack.isEmpty() && !newStack.isEmpty() && ItemStack.isSameItem(newStack, oldStack);
  }

  default boolean isGazeDisguise(ItemStack stack, Player player, @Nullable LivingEntity entity) {
    return false;
  }

  default boolean isNotReplaceableByPickAction(ItemStack stack, Player player, int inventorySlot) {
    return stack.isEnchanted();
  }

  default boolean canBeHurtBy(ItemStack stack, DamageSource source) {
    return true;
  }

  default String getCreatorModId(HolderLookup.Provider registries, ItemStack itemStack) {
    return BuiltInRegistries.ITEM.getKey(itemStack.getItem()).getNamespace();
  }

  /** 潜行时是否绕过方块使用。 */
  default boolean doesSneakBypassUse(ItemStack stack, Level level, net.minecraft.core.BlockPos pos, Player player) {
    return false;
  }

  /** 猪灵是否把该物品视为中立/货币（与原版金质装备一致）。 */
  default boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
    return stack.is(net.minecraft.tags.ItemTags.PIGLIN_SAFE_ARMOR);
  }
}
