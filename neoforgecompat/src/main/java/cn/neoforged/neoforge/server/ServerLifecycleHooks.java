package cn.neoforged.neoforge.server;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/** NeoForge 兼容层：服务端生命周期钩子。 */
public final class ServerLifecycleHooks {
  @Nullable
  private static volatile MinecraftServer currentServer;

  static {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
  }

  @Nullable
  public static MinecraftServer getCurrentServer() {
    return currentServer;
  }

  public static boolean hasServer() {
    return currentServer != null;
  }

  private ServerLifecycleHooks() {
  }
}
