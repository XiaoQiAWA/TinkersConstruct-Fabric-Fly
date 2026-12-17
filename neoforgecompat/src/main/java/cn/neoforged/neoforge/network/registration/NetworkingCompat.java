package cn.neoforged.neoforge.network.registration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import cn.neoforged.neoforge.network.handling.IPayloadHandler;

/** NeoForge 兼容层：网络注册桥接。 */
public final class NetworkingCompat {
  private NetworkingCompat() {
  }

  public static <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<T> type,
                                                                         StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                         IPayloadHandler<T> handler) {
    net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.serverboundPlay().register(type, codec);
    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(type,
      (payload, context) -> handler.handle(payload,
        new cn.neoforged.neoforge.network.handling.PayloadContext(context.player(),
          net.minecraft.network.protocol.PacketFlow.SERVERBOUND)));
  }

  public static <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<T> type,
                                                                          StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                          IPayloadHandler<T> handler) {
    net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(type, codec);
    if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) {
      ClientNetworkingCompat.registerClientbound(type, handler);
    }
  }

  /** 仅在两侧注册客户端可见的 payload 类型（接收端由客户端入口另行注册）。 */
  public static <T extends CustomPacketPayload> void registerClientboundType(CustomPacketPayload.Type<T> type,
                                                                             StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
    net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(type, codec);
  }
}
