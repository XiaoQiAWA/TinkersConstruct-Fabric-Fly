package cn.neoforged.neoforge.compat.mixin;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.network.PacketDistributor;
import cn.neoforged.neoforge.network.payload.SyncAttachmentPayload;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/** 运行期把 NeoForge 的实体扩展接口挂到原版实体上，并实现掉落捕获与附件存储。 */
@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExtension {
  /** NeoForge 中“当前正在收集的掉落物”集合，用于 LivingDropsEvent 拦截。 */
  @Unique
  @Nullable
  private Collection<ItemEntity> neocompat$captureDrops = null;

  /** NeoForge 附件数据，按附件类型区分。 */
  @Unique
  @Nullable
  private Map<AttachmentType<?>, Object> neocompat$attachments = null;

  @Override
  @Nullable
  public Collection<ItemEntity> captureDrops() {
    return neocompat$captureDrops;
  }

  @Override
  @Nullable
  public Collection<ItemEntity> captureDrops(@Nullable Collection<ItemEntity> value) {
    Collection<ItemEntity> previous = neocompat$captureDrops;
    neocompat$captureDrops = value;
    return previous;
  }

  @Unique
  private Map<AttachmentType<?>, Object> neocompat$attachmentMap() {
    if (neocompat$attachments == null) {
      neocompat$attachments = new IdentityHashMap<>();
    }
    return neocompat$attachments;
  }

  @Override
  @SuppressWarnings("unchecked")
  @Nullable
  public <T> T getData(AttachmentType<T> type) {
    if (neocompat$attachments != null) {
      Object existing = neocompat$attachments.get(type);
      if (existing != null) {
        return (T) existing;
      }
    }
    // 与 NeoForge 一致：附件缺失时按工厂惰性创建并缓存
    T created = type.create(this);
    if (created != null) {
      neocompat$attachmentMap().put(type, created);
    }
    return created;
  }

  @Override
  public <T> void setData(AttachmentType<T> type, T value) {
    if (value == null) {
      neocompat$attachmentMap().remove(type);
    } else {
      neocompat$attachmentMap().put(type, value);
    }
    neocompat$syncAttachment(type, value, false);
  }

  @Override
  public <T> boolean hasData(AttachmentType<T> type) {
    return neocompat$attachments != null && neocompat$attachments.containsKey(type);
  }

  @Override
  @SuppressWarnings("unchecked")
  @Nullable
  public <T> T removeData(AttachmentType<T> type) {
    if (neocompat$attachments == null) {
      return null;
    }
    T removed = (T) neocompat$attachments.remove(type);
    if (removed != null) {
      neocompat$syncAttachment(type, null, true);
    }
    return removed;
  }

  /** 若附件声明了同步编解码器，则在服务端把变化发给追踪该实体的玩家。 */
  @Unique
  private void neocompat$syncAttachment(AttachmentType<?> type, @Nullable Object value, boolean removal) {
    if (type.syncCodec() == null) {
      return;
    }
    Entity self = (Entity) (Object) this;
    if (self.level() == null || self.level().isClientSide()) {
      return;
    }
    Identifier id = neocompat$idOf(type);
    if (id == null) {
      return;
    }
    PacketDistributor.sendToPlayersTrackingEntity(self, new SyncAttachmentPayload(id, self.getId(), removal, value));
  }

  @Override
  public Map<AttachmentType<?>, Object> attachmentMap() {
    return neocompat$attachments == null ? Map.of() : neocompat$attachments;
  }

  @Override
  public void copyAttachmentsFrom(Entity from, boolean isDeath) {
    Map<AttachmentType<?>, Object> source = ((IEntityExtension) from).attachmentMap();
    if (source.isEmpty()) {
      return;
    }
    Map<AttachmentType<?>, Object> target = neocompat$attachmentMap();
    for (Map.Entry<AttachmentType<?>, Object> entry : source.entrySet()) {
      AttachmentType<?> type = entry.getKey();
      if (isDeath && !type.copyOnDeath()) {
        continue;
      }
      target.put(type, entry.getValue());
    }
  }

  /** 存档时把带编解码器的附件写入实体 NBT。 */
  @Inject(method = "saveWithoutId", at = @At("TAIL"))
  private void neocompat$saveAttachments(ValueOutput output, CallbackInfo ci) {
    if (neocompat$attachments == null || neocompat$attachments.isEmpty()) {
      return;
    }
    ValueOutput child = null;
    for (Map.Entry<AttachmentType<?>, Object> entry : neocompat$attachments.entrySet()) {
      AttachmentType<?> type = entry.getKey();
      Codec<?> codec = type.codec();
      if (codec == null) {
        continue;
      }
      Identifier id = neocompat$idOf(type);
      if (id == null) {
        continue;
      }
      if (child == null) {
        child = output.child("NeoForgeAttachments");
      }
      neocompat$store(child, id.getPath(), codec, entry.getValue());
    }
  }

  /** 读档时按注册表里的附件类型恢复。 */
  @Inject(method = "load", at = @At("TAIL"))
  private void neocompat$loadAttachments(ValueInput input, CallbackInfo ci) {
    input.child("NeoForgeAttachments").ifPresent(child -> {
      for (Map.Entry<Identifier, AttachmentType<?>> entry : CustomRegistries.values(NeoForgeRegistries.Keys.ATTACHMENT_TYPES).entrySet()) {
        AttachmentType<?> type = entry.getValue();
        Codec<?> codec = type.codec();
        if (codec == null) {
          continue;
        }
        neocompat$read(child, entry.getKey().getPath(), codec, type);
      }
    });
  }

  @Unique
  @Nullable
  private static Identifier neocompat$idOf(AttachmentType<?> type) {
    for (Map.Entry<Identifier, AttachmentType<?>> entry : CustomRegistries.values(NeoForgeRegistries.Keys.ATTACHMENT_TYPES).entrySet()) {
      if (entry.getValue() == type) {
        return entry.getKey();
      }
    }
    return null;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Unique
  private static void neocompat$store(ValueOutput output, String key, Codec codec, Object value) {
    output.store(key, codec, value);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Unique
  private void neocompat$read(ValueInput input, String key, Codec codec, AttachmentType type) {
    input.read(key, codec).ifPresent(value -> neocompat$attachmentMap().put(type, value));
  }

  /** 当处于收集状态时，把生成的掉落物拦截到集合里而不是直接丢进世界。 */
  @Redirect(
      method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
  private boolean neocompat$captureSpawnAtLocation(ServerLevel level, Entity entity) {
    if (neocompat$captureDrops != null) {
      neocompat$captureDrops.add((ItemEntity) entity);
      return true;
    }
    return level.addFreshEntity(entity);
  }
}
