package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * NeoForge 兼容层：注入到 {@link Level} 的扩展。
 *
 * <p>Fabric 没有能力缓存失效通知，因此 {@link #invalidateCapabilities} 为空实现。
 * 能力查询本身由 Mantle 的注入接口提供，这里不重复声明以避免默认方法冲突。</p>
 */
public interface ILevelExtension {
  /** 通知该位置的能力可能已变化。 */
  default void invalidateCapabilities(BlockPos pos) {
  }
}
