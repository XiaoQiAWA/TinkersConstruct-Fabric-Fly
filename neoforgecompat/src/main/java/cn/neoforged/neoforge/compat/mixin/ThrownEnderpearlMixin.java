package cn.neoforged.neoforge.compat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 兼容层：末影珍珠落地时广播 {@code EntityTeleportEvent.EnderPearl}。 */
@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {
  @Unique
  private static final ThreadLocal<EntityTeleportEvent.EnderPearl> neocompat$pearlEvent = new ThreadLocal<>();

  @ModifyExpressionValue(method = "onHit",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isAcceptingMessages()Z"))
  private boolean neocompat$fireEnderPearlEvent(boolean original, @Local(argsOnly = true) HitResult hitResult) {
    if (!original) {
      return false;
    }
    ThrownEnderpearl pearl = (ThrownEnderpearl) (Object) this;
    if (pearl.getOwner() instanceof ServerPlayer player) {
      Vec3 pos = pearl.oldPosition();
      EntityTeleportEvent.EnderPearl event = EventHooks.onEnderPearlLand(
          player, pos.x, pos.y, pos.z, pearl, 5.0F, hitResult);
      neocompat$pearlEvent.set(event);
      return !event.isCanceled();
    }
    return true;
  }

  @WrapOperation(method = "onHit",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;"))
  private ServerPlayer neocompat$pearlTeleport(ServerPlayer player, TeleportTransition transition,
                                               Operation<ServerPlayer> original) {
    EntityTeleportEvent.EnderPearl event = neocompat$pearlEvent.get();
    if (event != null && !event.isCanceled()) {
      transition = new TeleportTransition(transition.newLevel(), event.getTarget(),
          transition.deltaMovement(), transition.yRot(), transition.xRot(),
          transition.relatives(), transition.postTeleportTransition());
    }
    return original.call(player, transition);
  }

  @WrapOperation(method = "onHit",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
  private boolean neocompat$pearlDamage(ServerPlayer player, ServerLevel level, DamageSource source, float damage,
                                        Operation<Boolean> original) {
    EntityTeleportEvent.EnderPearl event = neocompat$pearlEvent.get();
    if (event != null && !event.isCanceled()) {
      damage = event.getAttackDamage();
    }
    return original.call(player, level, source, damage);
  }

  @Inject(method = "onHit", at = @At("RETURN"))
  private void neocompat$clearPearlEvent(HitResult hitResult, CallbackInfo ci) {
    neocompat$pearlEvent.remove();
  }
}
