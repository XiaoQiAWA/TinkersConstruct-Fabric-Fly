package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 客户端实体 tick 前后广播 {@code EntityTickEvent.Pre/Post}（与 NeoForge 注入点一致）。 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
  /** 客户端实体加入世界时广播 {@code EntityJoinLevelEvent}，取消则不加入。 */
  @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
  private void neocompat$fireEntityJoinLevel(Entity entity, CallbackInfo ci) {
    EntityJoinLevelEvent event = new EntityJoinLevelEvent(entity, (ClientLevel) (Object) this);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      ci.cancel();
    }
  }

  @WrapMethod(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V")
  private void neocompat$fireEntityTick(Entity entity, Operation<Void> original) {
    if (!EventHooks.fireEntityTickPre(entity).isCanceled()) {
      original.call(entity);
      EventHooks.fireEntityTickPost(entity);
    }
  }
}
