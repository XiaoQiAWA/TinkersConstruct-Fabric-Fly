package cn.neoforged.neoforge.event;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：命令注册事件。
 *
 * <p>Fabric 上由 {@code CommandRegistrationCallback} 桥接触发。</p>
 */
public class RegisterCommandsEvent extends Event {
  private final CommandDispatcher<CommandSourceStack> dispatcher;
  private final Commands.CommandSelection environment;
  private final CommandBuildContext context;

  public RegisterCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection environment,
                               CommandBuildContext context) {
    this.dispatcher = dispatcher;
    this.environment = environment;
    this.context = context;
  }

  public CommandDispatcher<CommandSourceStack> getDispatcher() {
    return dispatcher;
  }

  public Commands.CommandSelection getCommandSelection() {
    return environment;
  }

  public CommandBuildContext getBuildContext() {
    return context;
  }
}
