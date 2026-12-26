package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 兼容层：玩家开始/停止追踪实体时广播 {@link PlayerEvent.StartTracking} / {@link PlayerEvent.StopTracking}。 */
@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
  @Shadow
  @Final
  private Entity entity;

  @Inject(method = "addPairing", at = @At("HEAD"))
  private void neocompat$onStartTracking(ServerPlayer player, CallbackInfo ci) {
    NeoForgeRegistrationBridge.post(new PlayerEvent.StartTracking(player, this.entity));
  }

  @Inject(method = "removePairing", at = @At("HEAD"))
  private void neocompat$onStopTracking(ServerPlayer player, CallbackInfo ci) {
    NeoForgeRegistrationBridge.post(new PlayerEvent.StopTracking(player, this.entity));
  }
}
