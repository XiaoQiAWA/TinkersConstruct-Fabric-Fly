package cn.neoforged.neoforge.compat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.LookAt;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：{@code /teleport} 命令传送前广播 {@code EntityTeleportEvent.TeleportCommand}。 */
@Mixin(TeleportCommand.class)
public abstract class TeleportCommandMixin {
  @WrapMethod(method = "performTeleport")
  private static void neocompat$performTeleportWithEvent(CommandSourceStack source, Entity victim,
                                                         ServerLevel level, double x, double y, double z,
                                                         Set<Relative> relatives, float yRot, float xRot,
                                                         @Nullable LookAt lookAt, Operation<Void> original)
      throws CommandSyntaxException {
    EntityTeleportEvent.TeleportCommand event = EventHooks.onEntityTeleportCommand(victim, level, x, y, z);
    if (event.isCanceled()) {
      return;
    }
    original.call(source, victim, level, event.getTargetX(), event.getTargetY(), event.getTargetZ(),
        relatives, yRot, xRot, lookAt);
  }
}
