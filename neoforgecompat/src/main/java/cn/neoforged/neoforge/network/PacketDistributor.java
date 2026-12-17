package cn.neoforged.neoforge.network;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

/** NeoForge 兼容层：服务端发包工具。 */
public final class PacketDistributor {
  private PacketDistributor() {
  }

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    ServerPlayNetworking.send(player, payload);
    for (CustomPacketPayload extra : payloads) {
      ServerPlayNetworking.send(player, extra);
    }
  }

  public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    for (ServerPlayer player : PlayerLookup.tracking(level, pos)) {
      sendToPlayer(player, payload, payloads);
    }
  }

  public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    for (ServerPlayer player : PlayerLookup.tracking(entity)) {
      sendToPlayer(player, payload, payloads);
    }
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    for (ServerPlayer player : PlayerLookup.tracking(entity)) {
      sendToPlayer(player, payload, payloads);
    }
    if (entity instanceof ServerPlayer serverPlayer) {
      sendToPlayer(serverPlayer, payload, payloads);
    }
  }
}
