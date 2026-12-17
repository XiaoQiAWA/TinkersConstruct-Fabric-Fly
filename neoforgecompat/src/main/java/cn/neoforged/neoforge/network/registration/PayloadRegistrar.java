package cn.neoforged.neoforge.network.registration;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import cn.neoforged.neoforge.network.handling.IPayloadHandler;

/** NeoForge 兼容层：payload 注册器，桥接 Fabric 网络。 */
public class PayloadRegistrar {
  private final String version;

  public PayloadRegistrar(String version) {
    this.version = version;
  }

  public String version() {
    return version;
  }

  public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type,
                                                                       StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                       IPayloadHandler<T> handler) {
    NetworkingCompat.registerClientbound(type, codec, handler);
    return this;
  }

  public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type,
                                                                       StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                       IPayloadHandler<T> handler) {
    NetworkingCompat.registerServerbound(type, codec, handler);
    return this;
  }

  public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type,
                                                                            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                            IPayloadHandler<T> serverHandler,
                                                                            IPayloadHandler<T> clientHandler) {
    NetworkingCompat.registerServerbound(type, codec, serverHandler);
    NetworkingCompat.registerClientbound(type, codec, clientHandler);
    return this;
  }

  public PayloadRegistrar optional() {
    return this;
  }
}
