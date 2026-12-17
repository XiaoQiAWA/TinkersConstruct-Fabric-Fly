package cn.neoforged.neoforge.compat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.neoforge.client.ClientCommandSourceStack;
import cn.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/**
 * 兼容层：把 NeoForge 的客户端命令注册事件桥接到 Fabric 的客户端命令 API。
 *
 * <p>NeoForge 的客户端命令使用 {@code CommandSourceStack}，而 Fabric 使用
 * {@code FabricClientCommandSource}。两者命令树类型不同，因此这里保留一个
 * NeoForge 风格的调度器，并用一个透传节点把整条输入转发给该调度器执行。
 * 代价是失去了逐参数补全（仅提供原始字符串补全），但命令可以完整运行。</p>
 */
public final class ClientCommandBridge {
  private ClientCommandBridge() {
  }

  /** 注册 Fabric 客户端命令回调。 */
  public static void register() {
    ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
      CommandDispatcher<CommandSourceStack> neoDispatcher = new CommandDispatcher<>();
      NeoForgeRegistrationBridge.post(new RegisterClientCommandsEvent(neoDispatcher, buildContext));
      for (CommandNode<CommandSourceStack> node : neoDispatcher.getRoot().getChildren()) {
        registerProxy(dispatcher, neoDispatcher, node.getName());
      }
    });
  }

  private static void registerProxy(CommandDispatcher<FabricClientCommandSource> fabric,
                                    CommandDispatcher<CommandSourceStack> neoDispatcher, String name) {
    LiteralArgumentBuilder<FabricClientCommandSource> proxy = ClientCommands.literal(name)
        .executes(context -> execute(neoDispatcher, context.getSource(), name))
        .then(ClientCommands.argument("args", StringArgumentType.greedyString())
            .executes(context -> execute(neoDispatcher, context.getSource(),
                name + " " + StringArgumentType.getString(context, "args"))));
    try {
      fabric.register(proxy);
    } catch (RuntimeException exception) {
      // 客户端会为每个连接重建调度器；若已存在同名节点则忽略
    }
  }

  private static int execute(CommandDispatcher<CommandSourceStack> dispatcher, FabricClientCommandSource source, String input) {
    try {
      return dispatcher.execute(input, commandSourceStack(source));
    } catch (Exception exception) {
      source.sendError(Component.literal(exception.getMessage() == null ? exception.toString() : exception.getMessage()));
      return 0;
    }
  }

  private static CommandSourceStack commandSourceStack(FabricClientCommandSource source) {
    LocalPlayer player = source.getPlayer();
    CommandSource commandSource = new CommandSource() {
      @Override
      public void sendSystemMessage(Component message) {
        if (player != null) {
          player.sendSystemMessage(message);
        }
      }

      @Override
      public boolean acceptsSuccess() {
        return true;
      }

      @Override
      public boolean acceptsFailure() {
        return true;
      }

      @Override
      public boolean shouldInformAdmins() {
        return false;
      }
    };
    Vec3 position = player == null ? Vec3.ZERO : player.position();
    Vec2 rotation = player == null ? Vec2.ZERO : new Vec2(player.getXRot(), player.getYRot());
    return new ClientCommandSourceStack(commandSource, position, rotation, PermissionSet.ALL_PERMISSIONS, player);
  }
}
