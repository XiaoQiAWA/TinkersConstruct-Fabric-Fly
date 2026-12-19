package cn.neoforged.neoforge.compat.mixin;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;

/** 运行期把 NeoForge 的方块实体扩展接口挂到原版方块实体上，并实现附件存储与持久化。 */
@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements IBlockEntityExtension, RenderDataBlockEntity {
  /**
   * 把 NeoForge 的 {@code getModelData} 暴露给 Fabric 的渲染数据查询。
   *
   * <p>Fabric 的 {@code getBlockEntityRenderData} 会调用这个入口，而 NeoForge
   * 侧的原生方块模型（储罐液体、复刻材质等）都通过 {@code getModelData} 提供数据。
   * 缺少这一步时查询恒为空，储罐液体与复刻状态都不会进入模型。</p>
   */
  @Override
  public Object getRenderData() {
    return getModelData();
  }

  @Unique
  @Nullable
  private Map<AttachmentType<?>, Object> neocompat$attachments = null;

  /** NeoForge 的附加持久数据，随方块实体存档读写。 */
  @Unique
  private final net.minecraft.nbt.CompoundTag neocompat$persistentData = new net.minecraft.nbt.CompoundTag();

  @Override
  public net.minecraft.nbt.CompoundTag getPersistentData() {
    return neocompat$persistentData;
  }

  @Inject(method = "saveCustomOnly(Lnet/minecraft/world/level/storage/ValueOutput;)V", at = @At("TAIL"))
  private void neocompat$savePersistentData(ValueOutput output, CallbackInfo ci) {
    if (!neocompat$persistentData.isEmpty()) {
      output.store("NeoForgeData", net.minecraft.nbt.CompoundTag.CODEC, neocompat$persistentData);
    }
  }

  @Inject(method = "loadCustomOnly(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
  private void neocompat$loadPersistentData(ValueInput input, CallbackInfo ci) {
    input.read("NeoForgeData", net.minecraft.nbt.CompoundTag.CODEC).ifPresent(tag -> neocompat$persistentData.merge(tag));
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
  }

  @Override
  public <T> boolean hasData(AttachmentType<T> type) {
    return neocompat$attachments != null && neocompat$attachments.containsKey(type);
  }

  @Override
  @SuppressWarnings("unchecked")
  @Nullable
  public <T> T removeData(AttachmentType<T> type) {
    return neocompat$attachments == null ? null : (T) neocompat$attachments.remove(type);
  }

  @Override
  public Map<AttachmentType<?>, Object> attachmentMap() {
    return neocompat$attachments == null ? Map.of() : neocompat$attachments;
  }

  /** 存档时把带编解码器的附件写入方块实体 NBT。 */
  @Inject(method = "saveCustomOnly(Lnet/minecraft/world/level/storage/ValueOutput;)V", at = @At("TAIL"))
  private void neocompat$saveAttachments(ValueOutput output, CallbackInfo ci) {
    if (neocompat$attachments == null || neocompat$attachments.isEmpty()) {
      return;
    }
    ValueOutput child = null;
    for (Map.Entry<AttachmentType<?>, Object> entry : neocompat$attachments.entrySet()) {
      AttachmentType<?> type = entry.getKey();
      Codec<?> codec = type.codec();
      if (codec == null && !type.isValueIoSerializable()) {
        continue;
      }
      Identifier id = neocompat$idOf(type);
      if (id == null) {
        continue;
      }
      if (child == null) {
        child = output.child("NeoForgeAttachments");
      }
      if (type.isValueIoSerializable()) {
        ((cn.neoforged.neoforge.common.util.ValueIOSerializable) entry.getValue()).serialize(child.child(id.getPath()));
      } else {
        neocompat$store(child, id.getPath(), codec, entry.getValue());
      }
    }
  }

  /** 读档时按注册表里的附件类型恢复。 */
  @Inject(method = "loadCustomOnly(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
  private void neocompat$loadAttachments(ValueInput input, CallbackInfo ci) {
    input.child("NeoForgeAttachments").ifPresent(child -> {
      for (Map.Entry<Identifier, AttachmentType<?>> entry : CustomRegistries.values(NeoForgeRegistries.Keys.ATTACHMENT_TYPES).entrySet()) {
        AttachmentType<?> type = entry.getValue();
        if (type.isValueIoSerializable()) {
          child.child(entry.getKey().getPath()).ifPresent(sub -> {
            Object created = type.create(this);
            ((cn.neoforged.neoforge.common.util.ValueIOSerializable) created).deserialize(sub);
            neocompat$attachmentMap().put(type, created);
          });
          continue;
        }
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
}
