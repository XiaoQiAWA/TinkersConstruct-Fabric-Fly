package cn.neoforged.neoforge.network.payload;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

import javax.annotation.Nullable;

/**
 * NeoForge 兼容层：把某个实体的单个附件数据同步到客户端。
 *
 * <p>值本身用附件类型自己的 {@code sync} 编解码器编码，因此这里在编解码时按类型 ID 查表。</p>
 */
public record SyncAttachmentPayload(Identifier typeId, int entityId, boolean removal, @Nullable Object value)
    implements CustomPacketPayload {
  public static final Type<SyncAttachmentPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("neoforgeapi-fabric", "sync_attachment"));

  public static final StreamCodec<RegistryFriendlyByteBuf, SyncAttachmentPayload> STREAM_CODEC =
      StreamCodec.of(SyncAttachmentPayload::encode, SyncAttachmentPayload::decode);

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void encode(RegistryFriendlyByteBuf buffer, SyncAttachmentPayload payload) {
    buffer.writeIdentifier(payload.typeId);
    buffer.writeVarInt(payload.entityId);
    buffer.writeBoolean(payload.removal);
    if (!payload.removal) {
      AttachmentType<?> type = lookup(payload.typeId);
      StreamCodec codec = type == null ? null : type.syncCodec();
      if (codec == null) {
        throw new IllegalStateException("Missing sync codec for attachment " + payload.typeId);
      }
      codec.encode(buffer, payload.value);
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static SyncAttachmentPayload decode(RegistryFriendlyByteBuf buffer) {
    Identifier typeId = buffer.readIdentifier();
    int entityId = buffer.readVarInt();
    boolean removal = buffer.readBoolean();
    Object value = null;
    if (!removal) {
      AttachmentType<?> type = lookup(typeId);
      StreamCodec codec = type == null ? null : type.syncCodec();
      if (codec == null) {
        throw new IllegalStateException("Missing sync codec for attachment " + typeId);
      }
      value = codec.decode(buffer);
    }
    return new SyncAttachmentPayload(typeId, entityId, removal, value);
  }

  private static AttachmentType<?> lookup(Identifier id) {
    return CustomRegistries.values(NeoForgeRegistries.Keys.ATTACHMENT_TYPES).get(id);
  }

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
