package cn.neoforged.neoforge.network.handling;

import net.minecraft.world.entity.player.Player;

/** NeoForge 兼容层：payload 上下文。 */
public interface IPayloadContext {
  Player player();

  /**
   * 数据包方向。
   *
   * <p>Fabric 的发送/接收上下文是分开的类型，兼容层只按服务端侧判断：
   * 服务端收到表示 {@link PacketFlow#SERVERBOUND}，客户端收到表示 {@link PacketFlow#CLIENTBOUND}。</p>
   */
  default net.minecraft.network.protocol.PacketFlow flow() {
    return net.minecraft.network.protocol.PacketFlow.CLIENTBOUND;
  }

  void enqueueWork(Runnable runnable);

  void disconnect(net.minecraft.network.chat.Component reason);
}
