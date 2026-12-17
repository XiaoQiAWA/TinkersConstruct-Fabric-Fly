package cn.neoforged.neoforge.client.event;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import cn.neoforged.bus.api.Event;

import javax.annotation.Nullable;

/** NeoForge 兼容层：客户端网络连接事件。 */
public abstract class ClientPlayerNetworkEvent extends Event {
  @Nullable
  private final MultiPlayerGameMode multiPlayerGameMode;
  @Nullable
  private final LocalPlayer player;
  @Nullable
  private final Connection connection;

  protected ClientPlayerNetworkEvent(@Nullable MultiPlayerGameMode multiPlayerGameMode, @Nullable LocalPlayer player,
                                     @Nullable Connection connection) {
    this.multiPlayerGameMode = multiPlayerGameMode;
    this.player = player;
    this.connection = connection;
  }

  @Nullable
  public MultiPlayerGameMode getMultiPlayerGameMode() {
    return multiPlayerGameMode;
  }

  @Nullable
  public LocalPlayer getPlayer() {
    return player;
  }

  @Nullable
  public Connection getConnection() {
    return connection;
  }

  /** 玩家登录服务器完成。 */
  public static class LoggingIn extends ClientPlayerNetworkEvent {
    public LoggingIn(MultiPlayerGameMode controller, LocalPlayer player, Connection connection) {
      super(controller, player, connection);
    }
  }

  /** 玩家断开连接。 */
  public static class LoggingOut extends ClientPlayerNetworkEvent {
    public LoggingOut(@Nullable MultiPlayerGameMode controller, @Nullable LocalPlayer player, @Nullable Connection connection) {
      super(controller, player, connection);
    }
  }

  /** 客户端玩家重生。 */
  public static class Clone extends ClientPlayerNetworkEvent {
    private final LocalPlayer oldPlayer;

    public Clone(MultiPlayerGameMode controller, LocalPlayer oldPlayer, LocalPlayer newPlayer, Connection connection) {
      super(controller, newPlayer, connection);
      this.oldPlayer = oldPlayer;
    }

    public LocalPlayer getOldPlayer() {
      return oldPlayer;
    }

    public LocalPlayer getNewPlayer() {
      return getPlayer();
    }
  }
}
