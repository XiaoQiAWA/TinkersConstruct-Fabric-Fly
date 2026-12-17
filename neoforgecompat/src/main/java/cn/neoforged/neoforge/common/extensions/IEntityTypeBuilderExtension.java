package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * 兼容层：注入到 {@link EntityType.Builder} 的 NeoForge 扩展。
 *
 * <p>原版把追踪范围与更新间隔留在私有字段中，NeoForge 提供了链式设置方法。
 * 运行期实现由兼容层 Mixin 提供。</p>
 */
public interface IEntityTypeBuilderExtension<T extends Entity> {
  /** 设置客户端追踪范围（区块数）。 */
  default EntityType.Builder<T> setTrackingRange(int range) {
    throw new UnsupportedOperationException("运行期实现由兼容层 Mixin 提供");
  }

  /** 设置是否向客户端同步速度。 */
  default EntityType.Builder<T> setShouldReceiveVelocityUpdates(boolean value) {
    throw new UnsupportedOperationException("运行期实现由兼容层 Mixin 提供");
  }

  /** 设置位置更新间隔（刻）。 */
  default EntityType.Builder<T> setUpdateInterval(int interval) {
    throw new UnsupportedOperationException("运行期实现由兼容层 Mixin 提供");
  }
}
