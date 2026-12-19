package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

/** 服务端实体 tick 前后广播 {@code EntityTickEvent.Pre/Post}（与 NeoForge 注入点一致）。 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
  @WrapMethod(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V")
  private void neocompat$fireEntityTick(Entity entity, Operation<Void> original) {
    if (!EventHooks.fireEntityTickPre(entity).isCanceled()) {
      original.call(entity);
      EventHooks.fireEntityTickPost(entity);
    }
  }
}
