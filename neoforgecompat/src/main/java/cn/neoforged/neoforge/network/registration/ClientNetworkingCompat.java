package cn.neoforged.neoforge.network.registration;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import cn.neoforged.neoforge.network.handling.IPayloadHandler;
import cn.neoforged.neoforge.network.handling.PayloadContext;

/**
 * 仅客户端加载的网络桥接。
 *
 * <p>Fabric 的客户端网络 API 引用客户端类，放在独立类里可以避免专用服务器加载它。</p>
 */
final class ClientNetworkingCompat {
  private ClientNetworkingCompat() {
  }

  static <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type,
                                                                  IPayloadHandler<T> handler) {
    net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(type,
      (payload, context) -> handler.handle(payload, new PayloadContext(context.player(),
        net.minecraft.network.protocol.PacketFlow.CLIENTBOUND)));
  }
}
