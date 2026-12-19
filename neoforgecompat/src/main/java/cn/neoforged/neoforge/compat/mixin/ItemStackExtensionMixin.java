package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.Holder;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import cn.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 运行期把 NeoForge 的物品栈扩展接口挂到原版物品栈上。
 *
 * <p>这里还提供若干“类级”方法实现。多个模组会把自己的接口注入 {@code ItemStack}，
 * 若某方法只有两个互不相关的接口默认实现而类本身没有实现，JVM 会在调用点抛
 * {@code IncompatibleClassChangeError: Conflicting default methods}。类方法优先级最高，
 * 因此把这些高频重名方法固化到 {@code ItemStack} 上，彻底消除这类冲突；
 * 语义保持为“转发到物品级扩展”，与各模组的默认实现一致。</p>
 */
@Mixin(ItemStack.class)
public abstract class ItemStackExtensionMixin implements IItemStackExtension {
  /**
   * 兼容层：把 NeoForge 的 {@code Item#onItemUseFirst} 接回物品使用流程。
   *
   * <p>NeoForge 在 {@code ItemStack#useOn} 的冒险模式判定之后、正式使用物品之前调用
   * {@code onItemUseFirst}，物品返回非 {@code PASS} 时直接作为结果并跳过后续逻辑。
   * 匠魂工具的方块交互前置钩子（{@code BLOCK_INTERACT#beforeBlockUse}，例如斧头剥皮、
   * 铲子铺路、锄头耕地、剪刀采集）全部依赖这个入口。</p>
   */
  @org.spongepowered.asm.mixin.injection.Inject(
    method = "useOn",
    at = @org.spongepowered.asm.mixin.injection.At(
      value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"),
    cancellable = true)
  private void neocompat$onItemUseFirst(UseOnContext context,
                                        org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<InteractionResult> cir) {
    ItemStack stack = self();
    InteractionResult result = ((IItemExtension) stack.getItem()).onItemUseFirst(stack, context);
    if (result != InteractionResult.PASS) {
      cir.setReturnValue(result);
    }
  }

  private ItemStack self() {
    return (ItemStack) (Object) this;
  }

  /** 物品栈级的右键前置钩子，直接转发到物品级扩展（与其他模组的同名默认方法语义一致）。 */
  public InteractionResult onItemUseFirst(UseOnContext context) {
    ItemStack stack = self();
    Player player = context.getPlayer();
    if (player != null && !player.getAbilities().mayBuild
      && !stack.canPlaceOnBlockInAdventureMode(new BlockInWorld(context.getLevel(), context.getClickedPos(), false))) {
      return InteractionResult.PASS;
    }
    InteractionResult result = ((IItemExtension) stack.getItem()).onItemUseFirst(stack, context);
    if (result == InteractionResult.SUCCESS && player != null) {
      player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
    }
    return result;
  }

  /** 物品栈级的猪灵中立判定，直接转发到物品级扩展。 */
  public boolean makesPiglinsNeutral(LivingEntity wearer) {
    ItemStack stack = self();
    return ((IItemExtension) stack.getItem()).makesPiglinsNeutral(stack, wearer);
  }

  /** 物品栈级的附魔等级查询，直接转发到物品级扩展。 */
  public int getEnchantmentLevel(Holder<Enchantment> enchantment) {
    ItemStack stack = self();
    return ((IItemExtension) stack.getItem()).getEnchantmentLevel(stack, enchantment);
  }

  /** 耐久上限：转发到物品级扩展，使匠魂工具/护甲的伪装耐久生效。 */
  public int getMaxDamage() {
    ItemStack stack = self();
    return ((IItemExtension) stack.getItem()).getMaxDamage(stack);
  }

  /** 当前损伤值：转发到物品级扩展。 */
  public int getDamageValue() {
    ItemStack stack = self();
    return ((IItemExtension) stack.getItem()).getDamage(stack);
  }

  /** 设置损伤值：转发到物品级扩展。 */
  public void setDamageValue(int damage) {
    ItemStack stack = self();
    ((IItemExtension) stack.getItem()).setDamage(stack, damage);
  }

  /** 是否已受损：转发到物品级扩展。 */
  public boolean isDamaged() {
    ItemStack stack = self();
    return stack.isDamageableItem() && ((IItemExtension) stack.getItem()).isDamaged(stack);
  }

  /** 物品能力判定：转发到物品级扩展。 */
  public boolean canPerformAction(cn.neoforged.neoforge.common.ItemAbility ability) {
    ItemStack stack = self();
    return ((IItemExtension) stack.getItem()).canPerformAction(stack, ability);
  }

  /**
   * 损耗物品：NeoForge 在真正扣除耐久前先询问物品的 {@code damageItem}。
   * 匠魂工具/护甲依赖该入口接管耐久扣除，返回 0 表示物品已自行处理损耗。
   */
  @com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod(
    method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V")
  private void neocompat$damageItem(int amount, net.minecraft.server.level.ServerLevel level,
                                    @org.jetbrains.annotations.Nullable net.minecraft.server.level.ServerPlayer player,
                                    java.util.function.Consumer<ItemStack> onBreak,
                                    com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
    ItemStack stack = self();
    int modified = ((IItemExtension) stack.getItem()).damageItem(stack, amount, player, onBreak);
    original.call(modified, level, player, onBreak);
  }
}
