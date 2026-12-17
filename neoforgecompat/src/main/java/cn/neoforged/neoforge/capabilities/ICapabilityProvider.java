package cn.neoforged.neoforge.capabilities;

import org.jspecify.annotations.Nullable;

/**
 * 兼容层：通用能力提供者。
 *
 * @param <O> 提供能力的对象类型
 * @param <C> 额外上下文类型
 * @param <T> 能力类型
 */
@FunctionalInterface
public interface ICapabilityProvider<O, C, T> {
  /** 返回能力实例，不可用时返回 {@code null}。 */
  @Nullable
  T getCapability(O object, C context);
}
