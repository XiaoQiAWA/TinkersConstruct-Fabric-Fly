package cn.neoforged.neoforge.client;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/**
 * 兼容层：让 {@link CommandSourceStack} 能在客户端使用。
 *
 * <p>客户端没有服务端世界与服务器实例，因此覆写相关方法并禁用“发给管理员”的广播。</p>
 */
public class ClientCommandSourceStack extends CommandSourceStack {
  public ClientCommandSourceStack(CommandSource source, Vec3 position, Vec2 rotation, PermissionSet permissions, Entity executing) {
    super(source, position, rotation, (ServerLevel) null, permissions, (MinecraftServer) null, executing);
  }

  @Override
  public void sendSuccess(Supplier<Component> message, boolean sendToAdmins) {
    // 客户端没有管理员列表，禁止向管理员广播，避免空指针
    super.sendSuccess(message, false);
  }

  @Override
  public MinecraftServer getServer() {
    throw new UnsupportedOperationException("Attempted to get server in a client command");
  }

  @Override
  public ServerLevel getLevel() {
    throw new UnsupportedOperationException("Attempted to get server level in a client command");
  }
}
