package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.player.Player;
import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

/** 玩家 tick 前后广播 {@code PlayerTickEvent.Pre/Post}（服务端经 ServerPlayer#doTick 调用 Player#tick）。 */
@Mixin(Player.class)
public abstract class PlayerMixin {
  @WrapMethod(method = "tick()V")
  private void neocompat$firePlayerTick(Operation<Void> original) {
    Player self = (Player) (Object) this;
    EventHooks.firePlayerTickPre(self);
    original.call();
    EventHooks.firePlayerTickPost(self);
  }
}
