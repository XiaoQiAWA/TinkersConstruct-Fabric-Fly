package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.common.damagesource.DamageContainer;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import cn.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import cn.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import cn.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import cn.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import cn.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.EntityTeleportEvent;
import cn.neoforged.neoforge.compat.TeleportCompat;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.Map;

/** 把 NeoForge 的生物死亡、掉落、经验事件桥接到原版 {@link LivingEntity} 流程。 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
  @Shadow
  protected boolean dead;

  @Shadow
  protected int lastHurtByPlayerMemoryTime;

  /** 在实体真正死亡前触发 LivingDeathEvent（与 NeoForge 时机一致）。 */
  @Inject(method = "die", at = @At("HEAD"), cancellable = true)
  private void neocompat$fireLivingDeath(DamageSource source, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    if (!self.isRemoved() && !this.dead) {
      LivingDeathEvent event = new LivingDeathEvent(self, source);
      NeoForgeRegistrationBridge.post(event);
      if (event.isCanceled()) {
        ci.cancel();
      }
    }
  }

  /** 掉落生成前开始收集，避免掉落物提前进入世界。 */
  @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
  private void neocompat$startCaptureDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
    ((IEntityExtension) (Object) this).captureDrops(new ArrayList<>());
  }

  /** 掉落生成结束后触发 LivingDropsEvent，未被取消则把掉落物放回世界。 */
  @Inject(method = "dropAllDeathLoot", at = @At("RETURN"))
  private void neocompat$fireLivingDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    Collection<ItemEntity> drops = ((IEntityExtension) self).captureDrops(null);
    if (drops == null) {
      return;
    }
    LivingDropsEvent event = new LivingDropsEvent(self, source, drops, this.lastHurtByPlayerMemoryTime > 0);
    NeoForgeRegistrationBridge.post(event);
    if (!event.isCanceled()) {
      drops.forEach(level::addFreshEntity);
    }
  }

  /** 用 LivingExperienceDropEvent 调整生物掉落的经验。 */
  @Redirect(
      method = "dropExperience",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"))
  private void neocompat$modifyExperienceDrop(ServerLevel level, Vec3 pos, int amount) {
    LivingEntity self = (LivingEntity) (Object) this;
    LivingExperienceDropEvent event = new LivingExperienceDropEvent(self, self.getLastHurtByPlayer(), amount);
    NeoForgeRegistrationBridge.post(event);
    ExperienceOrb.award(level, pos, event.isCanceled() ? 0 : event.getDroppedExperience());
  }

  /**
   * 与 NeoForge 一致：一次击退只广播一次 {@link LivingKnockBackEvent}，携带 strength/x/z 三个分量；
   * 取消时直接返回（不再击退），否则用事件修改后的三个分量继续原版逻辑。
   */
  @WrapMethod(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V")
  private void neocompat$fireKnockback(double strength, double x, double z, DamageSource source, float damage, boolean flag,
                                        Operation<Void> original) {
    LivingEntity self = (LivingEntity) (Object) this;
    LivingKnockBackEvent event = new LivingKnockBackEvent(self, (float) strength, x, z);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      return;
    }
    original.call((double) event.getStrength(), event.getRatioX(), event.getRatioZ(), source, damage, flag);
  }

  /** 当前伤害序列的容器栈（支持反伤等嵌套伤害）。 */
  @Unique
  private static final ThreadLocal<Deque<DamageContainer>> neocompat$damageContainers =
    ThreadLocal.withInitial(ArrayDeque::new);

  /** 伤害流程入口：广播 {@code LivingIncomingDamageEvent}，并在结算后广播 {@code LivingDamageEvent.Post}。 */
  @WrapMethod(method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V")
  private void neocompat$incomingDamage(ServerLevel level, DamageSource source, float amount, Operation<Void> original) {
    LivingEntity self = (LivingEntity) (Object) this;
    DamageContainer container = new DamageContainer(source, amount);
    LivingIncomingDamageEvent event = new LivingIncomingDamageEvent(self, container);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      return;
    }
    Deque<DamageContainer> stack = neocompat$damageContainers.get();
    stack.push(container);
    float healthBefore = self.getHealth();
    try {
      original.call(level, source, container.getNewDamage());
    } finally {
      stack.pop();
      if (stack.isEmpty()) {
        neocompat$damageContainers.remove();
      }
    }
    // 结算后记录实际扣血并广播 Post 事件；吸收护盾已由原版在健康值之外处理
    float dealt = Math.max(0.0F, healthBefore - self.getHealth());
    container.setNewDamage(dealt);
    container.captureInflictedDamage();
    CommonHooks.onLivingDamagePost(self, container);
  }

  /** 护甲减伤后记录到伤害容器。 */
  @WrapOperation(method = "actuallyHurt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
  private float neocompat$recordArmorReduction(LivingEntity self, DamageSource source, float amount, Operation<Float> original) {
    float reduced = original.call(self, source, amount);
    Deque<DamageContainer> stack = neocompat$damageContainers.get();
    if (!stack.isEmpty()) {
      DamageContainer container = stack.peek();
      container.setReduction(DamageContainer.Reduction.ARMOR, Math.max(0.0F, amount - reduced));
      container.setNewDamage(reduced);
    }
    return reduced;
  }

  /** 附魔/状态效果减伤后广播 {@code LivingDamageEvent.Pre}，允许修正最终伤害值。 */
  @WrapOperation(method = "actuallyHurt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
  private float neocompat$magicReductionAndDamagePre(LivingEntity self, DamageSource source, float amount, Operation<Float> original) {
    float reduced = original.call(self, source, amount);
    Deque<DamageContainer> stack = neocompat$damageContainers.get();
    if (!stack.isEmpty()) {
      DamageContainer container = stack.peek();
      container.setReduction(DamageContainer.Reduction.ENCHANTMENTS, Math.max(0.0F, amount - reduced));
      container.setNewDamage(reduced);
      return CommonHooks.onLivingDamagePre(self, container);
    }
    return reduced;
  }

  /** 装备变化检测完成后广播 {@code LivingEquipmentChangeEvent}（覆盖主副手与护甲槽）。 */
  @Inject(method = "collectEquipmentChanges", at = @At("RETURN"))
  private void neocompat$fireEquipmentChanges(Map<EquipmentSlot, ItemStack> lastEquipmentItems,
                                              CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> cir) {
    Map<EquipmentSlot, ItemStack> changed = cir.getReturnValue();
    if (changed == null || changed.isEmpty()) {
      return;
    }
    LivingEntity self = (LivingEntity) (Object) this;
    for (Map.Entry<EquipmentSlot, ItemStack> entry : changed.entrySet()) {
      ItemStack previous = lastEquipmentItems == null ? ItemStack.EMPTY : lastEquipmentItems.get(entry.getKey());
      if (previous == null) {
        previous = ItemStack.EMPTY;
      }
      NeoForgeRegistrationBridge.post(new LivingEquipmentChangeEvent(self, entry.getKey(), previous, entry.getValue()));
    }
  }

  /** 起跳后广播 {@code LivingJumpEvent}。 */
  @Inject(method = "jumpFromGround", at = @At("TAIL"))
  private void neocompat$fireLivingJump(CallbackInfo ci) {
    CommonHooks.onLivingJump((LivingEntity) (Object) this);
  }

  /** 可见度查询时广播 {@code LivingVisibilityEvent}。 */
  @WrapMethod(method = "getVisibilityPercent(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)D")
  private double neocompat$visibility(ServerLevel level, Entity lookingEntity, Operation<Double> original) {
    LivingEntity self = (LivingEntity) (Object) this;
    double percent = original.call(level, lookingEntity);
    return CommonHooks.getEntityVisibilityMultiplier(self, lookingEntity, percent);
  }

  /** 弹药查询时广播 {@code LivingGetProjectileEvent}。 */
  @WrapMethod(method = "getProjectile(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;")
  private ItemStack neocompat$getProjectile(ItemStack heldWeapon, Operation<ItemStack> original) {
    LivingEntity self = (LivingEntity) (Object) this;
    ItemStack ammo = original.call(heldWeapon);
    return CommonHooks.getProjectile(self, heldWeapon, ammo);
  }

  /** 状态效果施加前广播 {@code MobEffectEvent.Applicable}，并让事件决定是否施加。 */
  @Redirect(
      method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
  private boolean neocompat$canMobEffectBeApplied(LivingEntity self, net.minecraft.world.effect.MobEffectInstance newEffect,
                                                  net.minecraft.world.effect.MobEffectInstance argEffect, Entity source) {
    return cn.neoforged.neoforge.common.CommonHooks.canMobEffectBeApplied(self, newEffect, source);
  }

  /** 施加状态效果时广播 {@code MobEffectEvent.Added}（包含已有同类效果的旧实例）。 */
  @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
      at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", shift = At.Shift.AFTER))
  private void neocompat$fireEffectAdded(net.minecraft.world.effect.MobEffectInstance newEffect, Entity source, CallbackInfoReturnable<Boolean> cir) {
    LivingEntity self = (LivingEntity) (Object) this;
    // 这里拿不到局部变量 effect，直接按效果类型查询当前实例（与 NeoForge 的 oldEffectInstance 等价）
    MobEffectInstance oldEffect = self.getEffect(newEffect.getEffect());
    NeoForgeRegistrationBridge.post(new cn.neoforged.neoforge.event.entity.living.MobEffectEvent.Added(self, oldEffect, newEffect, source));
  }

  /** 坠落伤害计算前广播 {@code LivingFallEvent}，允许取消或改写坠落距离与伤害倍率。 */
  @WrapMethod(method = "calculateFallDamage(DF)I")
  private int neocompat$fireLivingFall(double distance, float damageMultiplier, Operation<Integer> original) {
    LivingEntity self = (LivingEntity) (Object) this;
    var event = cn.neoforged.neoforge.common.CommonHooks.onLivingFall(self, distance, damageMultiplier);
    if (event.isCanceled()) {
      return 0;
    }
    return original.call(event.getDistance(), event.getDamageMultiplier());
  }

  /** 移除状态效果前广播可取消的 {@code MobEffectEvent.Remove}。 */
  @WrapMethod(method = "removeEffect(Lnet/minecraft/core/Holder;)Z")
  private boolean neocompat$fireEffectRemove(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                              Operation<Boolean> original) {
    if (cn.neoforged.neoforge.event.EventHooks.onEffectRemoved((LivingEntity) (Object) this, effect)) {
      return false;
    }
    return original.call(effect);
  }

  /** 效果到期时广播可取消的 {@code MobEffectEvent.Expired}；取消则保留该效果继续计时。 */
  @Redirect(method = "tickEffects",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;tickServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Runnable;)Z"))
  private boolean neocompat$fireEffectExpired(net.minecraft.world.effect.MobEffectInstance effect, ServerLevel level,
                                              LivingEntity entity, Runnable onUpdate) {
    if (!effect.tickServer(level, entity, onUpdate)) {
      var event = new cn.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired(entity, effect);
      NeoForgeRegistrationBridge.post(event);
      return event.isCanceled();
    }
    return true;
  }

  /** 当前 {@code applyItemBlocking} 调用的上下文（支持嵌套调用）。 */
  @Unique
  private static final class ShieldContext {
    final DamageSource source;
    final float damage;
    LivingShieldBlockEvent event;

    ShieldContext(DamageSource source, float damage) {
      this.source = source;
      this.damage = damage;
    }
  }

  @Unique
  private static final ThreadLocal<Deque<ShieldContext>> neocompat$shieldContexts =
      ThreadLocal.withInitial(ArrayDeque::new);

  /**
   * 在 {@code applyItemBlocking} 中广播 {@code LivingShieldBlockEvent}：
   * 与 NeoForge 一致，事件可决定是否格挡、格挡多少伤害以及盾牌消耗的耐久。
   */
  @WrapMethod(method = "applyItemBlocking")
  private Optional<Float> neocompat$applyItemBlockingWithEvent(ServerLevel level, DamageSource source, float damage,
                                                               Operation<Optional<Float>> original) {
    Deque<ShieldContext> stack = neocompat$shieldContexts.get();
    ShieldContext context = new ShieldContext(source, damage);
    stack.push(context);
    Optional<Float> result;
    try {
      result = original.call(level, source, damage);
    } finally {
      stack.pop();
      if (stack.isEmpty()) {
        neocompat$shieldContexts.remove();
      }
    }
    if (context.event == null) {
      return result;
    }
    if (!context.event.getBlocked()) {
      return Optional.empty();
    }
    return Optional.of(context.event.getBlockedDamage());
  }

  @WrapOperation(method = "applyItemBlocking",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/BlocksAttacks;hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;F)V"))
  private void neocompat$fireShieldBlock(BlocksAttacks blocksAttacks, Level level, ItemStack item, LivingEntity user,
                                         InteractionHand hand, float damage, Operation<Void> original) {
    ShieldContext context = neocompat$shieldContexts.get().peek();
    if (context == null) {
      original.call(blocksAttacks, level, item, user, hand, damage);
      return;
    }
    DamageContainer container = new DamageContainer(context.source, context.damage);
    LivingShieldBlockEvent event = new LivingShieldBlockEvent(user, container, damage, true);
    NeoForgeRegistrationBridge.post(event);
    context.event = event;
    if (!event.getBlocked()) {
      return;
    }
    container.setBlockedDamage(event);
    int shieldDamage = event.shieldDamage();
    if (shieldDamage >= 0) {
      neocompat$hurtBlockingItem(level, item, user, hand, shieldDamage);
    } else {
      original.call(blocksAttacks, level, item, user, hand, event.getBlockedDamage());
    }
  }

  @WrapOperation(method = "applyItemBlocking",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;blockUsingItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;FZ)V"))
  private void neocompat$blockUsingItemWithEvent(LivingEntity self, ServerLevel level, LivingEntity attacker,
                                                 DamageSource source, float damage, boolean fullyBlocked,
                                                 Operation<Void> original) {
    ShieldContext context = neocompat$shieldContexts.get().peek();
    if (context != null && context.event != null) {
      if (!context.event.getBlocked()) {
        return;
      }
      original.call(self, level, attacker, source, damage, context.event.getBlockedDamage() >= context.damage);
      return;
    }
    original.call(self, level, attacker, source, damage, fullyBlocked);
  }

  /** 与 NeoForge 扩展的 {@code hurtBlockingItem(..., fixedDamage)} 一致：扣除指定耐久。 */
  @Unique
  private static void neocompat$hurtBlockingItem(Level level, ItemStack item, LivingEntity user, InteractionHand hand,
                                                 int fixedDamage) {
    if (user instanceof Player player) {
      if (!level.isClientSide()) {
        player.awardStat(Stats.ITEM_USED.get(item.getItem()));
      }
      if (fixedDamage > 0) {
        item.hurtAndBreak(fixedDamage, user, hand.asEquipmentSlot());
      }
    }
  }

  /** 物品使用完成时广播 {@code LivingEntityUseItemEvent.Finish}，并采用事件改写后的结果物品。 */
  @WrapOperation(method = "completeUsingItem",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
  private ItemStack neocompat$finishUsingItemWithEvent(ItemStack stack, Level level, LivingEntity user,
                                                       Operation<ItemStack> original) {
    LivingEntity self = (LivingEntity) (Object) this;
    ItemStack copy = stack.copy();
    int duration = self.getUseItemRemainingTicks();
    ItemStack result = original.call(stack, level, user);
    return EventHooks.onItemUseFinish(self, copy, duration, result);
  }

  /** 随机传送（末影人/消耗物品）时广播对应的 {@code EntityTeleportEvent} 子类。 */
  @WrapOperation(method = "checkPositionAndTeleport",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;teleportTo(DDD)V"))
  private void neocompat$randomTeleportWithEvent(LivingEntity self, double x, double y, double z,
                                                 Operation<Void> original) {
    if (self.level() instanceof ServerLevel) {
      ItemStack consumed = TeleportCompat.currentConsumedStack();
      EntityTeleportEvent event = null;
      if (!consumed.isEmpty()) {
        event = EventHooks.onItemConsumptionTeleport(self, consumed, x, y, z);
      } else if (self instanceof Enderman) {
        event = EventHooks.onEnderTeleport(self, x, y, z);
      }
      if (event != null) {
        if (event.isCanceled()) {
          TeleportCompat.markTeleportCanceled();
          return;
        }
        x = event.getTargetX();
        y = event.getTargetY();
        z = event.getTargetZ();
      }
    }
    original.call(self, x, y, z);
  }

  @ModifyReturnValue(method = "checkPositionAndTeleport", at = @At("RETURN"))
  private boolean neocompat$applyRandomTeleportCancel(boolean original) {
    return TeleportCompat.consumeTeleportCanceled() ? false : original;
  }

  /** 收集死亡流程中通过 {@code drop} 抛出的物品。 */
  @Redirect(method = "drop", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
  private boolean neocompat$captureDeathDrop(Level level, Entity entity) {
    Collection<ItemEntity> capture = ((IEntityExtension) (Object) this).captureDrops();
    if (capture != null) {
      capture.add((ItemEntity) entity);
      return true;
    }
    return level.addFreshEntity(entity);
  }
}
