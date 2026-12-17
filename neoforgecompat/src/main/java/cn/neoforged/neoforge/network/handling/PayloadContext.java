package cn.neoforged.neoforge.network.handling;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;

/** 将 Fabric 网络上下文适配为 NeoForge 风格上下文。 */
public final class PayloadContext implements IPayloadContext {
  private final Player player;
  private final PacketFlow flow;

  public PayloadContext(Player player, PacketFlow flow) {
    this.player = player;
    this.flow = flow;
  }

  @Override
  public Player player() {
    return player;
  }

  @Override
  public PacketFlow flow() {
    return flow;
  }

  @Override
  public void enqueueWork(Runnable runnable) {
    // Fabric 的全局接收器默认已在主线程执行对应逻辑。
    runnable.run();
  }

  @Override
  public void disconnect(Component reason) {
    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
      serverPlayer.connection.disconnect(reason);
    }
  }
}
