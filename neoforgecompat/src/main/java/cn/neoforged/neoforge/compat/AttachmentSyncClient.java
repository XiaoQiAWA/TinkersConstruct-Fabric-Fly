package cn.neoforged.neoforge.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.network.payload.SyncAttachmentPayload;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

/** 客户端：接收服务端同步的实体附件并写入本地实体。 */
final class AttachmentSyncClient {
  private AttachmentSyncClient() {
  }

  static void handle(SyncAttachmentPayload payload) {
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft.level == null) {
      return;
    }
    Entity entity = minecraft.level.getEntity(payload.entityId());
    if (entity == null) {
      return;
    }
    AttachmentType<?> type = CustomRegistries.values(NeoForgeRegistries.Keys.ATTACHMENT_TYPES).get(payload.typeId());
    if (type == null) {
      return;
    }
    IEntityExtension extension = (IEntityExtension) entity;
    if (payload.removal()) {
      extension.removeData(type);
    } else {
      setDataRaw(extension, type, payload.value());
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void setDataRaw(IEntityExtension extension, AttachmentType type, Object value) {
    extension.setData(type, value);
  }
}
