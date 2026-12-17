package cn.neoforged.neoforge.network.handling;

/** NeoForge 兼容层：payload 处理器。 */
@FunctionalInterface
public interface IPayloadHandler<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> {
  void handle(T payload, IPayloadContext context);
}
