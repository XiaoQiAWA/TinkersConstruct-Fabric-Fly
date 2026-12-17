package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.item.ItemEntity;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.capabilities.EntityCapability;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Map;

/** 兼容层：注入到 {@link Entity} 的 NeoForge 扩展。 */
public interface IEntityExtension {
  /** 实体的流体交互状态。 */
  default EntityFluidInteraction getFluidInteraction() {
    return ((Entity) this).fluidInteraction;
  }

  /** 当前正在收集掉落物时返回该集合，否则为 {@code null}。 */
  @Nullable
  default Collection<ItemEntity> captureDrops() {
    return null;
  }

  /** 开始或结束掉落收集，返回上一次的收集集合。 */
  @Nullable
  default Collection<ItemEntity> captureDrops(@Nullable Collection<ItemEntity> value) {
    return null;
  }

  /** 读取实体上的附件数据。 */
  @Nullable
  default <T> T getData(AttachmentType<T> type) {
    return null;
  }

  /** 读取实体上的附件数据（与 NeoForge 一致的 Supplier 重载）。 */
  @Nullable
  default <T> T getData(java.util.function.Supplier<AttachmentType<T>> type) {
    return getData(type.get());
  }

  /** 写入实体上的附件数据。 */
  default <T> void setData(AttachmentType<T> type, T value) {
  }

  /** 写入实体上的附件数据（Supplier 重载）。 */
  default <T> void setData(java.util.function.Supplier<AttachmentType<T>> type, T value) {
    setData(type.get(), value);
  }

  /** 实体是否持有该附件。 */
  default <T> boolean hasData(AttachmentType<T> type) {
    return false;
  }

  /** 实体是否持有该附件（Supplier 重载）。 */
  default <T> boolean hasData(java.util.function.Supplier<AttachmentType<T>> type) {
    return hasData(type.get());
  }

  /** 移除并返回实体上的附件数据。 */
  @Nullable
  default <T> T removeData(AttachmentType<T> type) {
    return null;
  }

  /** 移除并返回实体上的附件数据（Supplier 重载）。 */
  @Nullable
  default <T> T removeData(java.util.function.Supplier<AttachmentType<T>> type) {
    return removeData(type.get());
  }

  /** 读取附件，不存在时用附件工厂创建并写入。 */
  default <T> T getDataOrCreate(AttachmentType<T> type) {
    T existing = getData(type);
    if (existing == null) {
      existing = type.create((Entity) this);
      setData(type, existing);
    }
    return existing;
  }

  /** 返回实体全部附件的映射（只读视图）。 */
  default Map<AttachmentType<?>, Object> attachmentMap() {
    return Map.of();
  }

  /** 从另一个实体复制附件，{@code isDeath} 时只复制标记了死亡复制的附件。 */
  default void copyAttachmentsFrom(Entity from, boolean isDeath) {
  }

  /** 查询实体能力。 */
  @Nullable
  default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
    return capability.getCapability((Entity) this, context);
  }

  /** 查询无上下文实体能力。 */
  @Nullable
  default <T> T getCapability(EntityCapability<T, Void> capability) {
    return capability.getCapability((Entity) this, null);
  }
}
