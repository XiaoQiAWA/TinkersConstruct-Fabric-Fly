package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import cn.neoforged.neoforge.attachment.AttachmentType;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * 兼容层：注入到 {@link BlockEntity} 的 NeoForge 扩展。
 *
 * <p>Fabric 在渲染时按位置查询方块实体渲染数据，因此这里只需触发方块更新，
 * 让区块重新构建即可达到 NeoForge 的模型数据刷新效果。</p>
 */
public interface IBlockEntityExtension {
  /** 方块实体加入世界后调用。 */
  default void onLoad() {
  }

  /**
   * NeoForge 的方块实体附加持久数据。
   *
   * <p>原版把模组自定义数据存进 {@code NeoForgeData} 复合标签，这里由兼容层的
   * Mixin 提供实际存储；未安装运行期实现时返回空标签。</p>
   */
  default net.minecraft.nbt.CompoundTag getPersistentData() {
    return new net.minecraft.nbt.CompoundTag();
  }

  /** 该方块实体提供给模型的数据。 */
  default cn.neoforged.neoforge.model.data.ModelData getModelData() {
    return cn.neoforged.neoforge.model.data.ModelData.EMPTY;
  }

  /** 请求刷新该方块实体的模型数据。 */
  default void requestModelDataUpdate() {
    BlockEntity self = (BlockEntity) this;
    Level level = self.getLevel();
    if (level != null && level.isClientSide()) {
      level.setBlocksDirty(self.getBlockPos(), self.getBlockState(), self.getBlockState());
    }
  }

  /** 读取方块实体上的附件数据。 */
  @Nullable
  default <T> T getData(AttachmentType<T> type) {
    return null;
  }

  /** 读取方块实体上的附件数据（Supplier 重载）。 */
  @Nullable
  default <T> T getData(java.util.function.Supplier<AttachmentType<T>> type) {
    return getData(type.get());
  }

  /** 写入方块实体上的附件数据。 */
  default <T> void setData(AttachmentType<T> type, T value) {
  }

  /** 写入方块实体上的附件数据（Supplier 重载）。 */
  default <T> void setData(java.util.function.Supplier<AttachmentType<T>> type, T value) {
    setData(type.get(), value);
  }

  /** 方块实体是否持有该附件。 */
  default <T> boolean hasData(AttachmentType<T> type) {
    return false;
  }

  /** 移除并返回方块实体上的附件数据。 */
  @Nullable
  default <T> T removeData(AttachmentType<T> type) {
    return null;
  }

  /** 读取附件，不存在时用附件工厂创建并写入。 */
  default <T> T getDataOrCreate(AttachmentType<T> type) {
    T existing = getData(type);
    if (existing == null) {
      existing = type.create((BlockEntity) this);
      setData(type, existing);
    }
    return existing;
  }

  /** 返回方块实体全部附件的映射（只读视图）。 */
  default Map<AttachmentType<?>, Object> attachmentMap() {
    return Map.of();
  }
}
