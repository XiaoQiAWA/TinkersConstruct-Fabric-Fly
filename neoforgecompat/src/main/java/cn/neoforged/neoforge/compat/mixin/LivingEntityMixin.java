package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import cn.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import cn.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import cn.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;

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
