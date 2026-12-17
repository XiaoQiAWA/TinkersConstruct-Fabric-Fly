package cn.neoforged.neoforge.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** NeoForge 兼容层：客户端发包。 */
public final class ClientPacketDistributor {
  private ClientPacketDistributor() {
  }

  public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... payloads) {
    ClientPlayNetworking.send(payload);
    for (CustomPacketPayload extra : payloads) {
      ClientPlayNetworking.send(extra);
    }
  }
}
