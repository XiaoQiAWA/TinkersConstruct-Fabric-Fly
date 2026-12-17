package cn.neoforged.neoforge.capabilities;

import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * NeoForge 兼容层：按方块实体类型注册的能力提供者。
 *
 * @param <E> 方块实体类型
 * @param <T> 能力类型
 * @param <C> 上下文类型
 */
@FunctionalInterface
public interface BlockEntityCapabilityProvider<E extends BlockEntity, T, C> {
  T getCapability(E blockEntity, C context);
}
