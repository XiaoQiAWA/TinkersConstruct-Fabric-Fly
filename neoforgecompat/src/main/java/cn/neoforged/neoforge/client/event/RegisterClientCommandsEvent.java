package cn.neoforged.neoforge.client.event;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：客户端命令注册事件。 */
public class RegisterClientCommandsEvent extends Event {
  private final CommandDispatcher<CommandSourceStack> dispatcher;
  private final CommandBuildContext context;

  public RegisterClientCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
    this.dispatcher = dispatcher;
    this.context = context;
  }

  public CommandDispatcher<CommandSourceStack> getDispatcher() {
    return dispatcher;
  }

  public CommandBuildContext getBuildContext() {
    return context;
  }
}
