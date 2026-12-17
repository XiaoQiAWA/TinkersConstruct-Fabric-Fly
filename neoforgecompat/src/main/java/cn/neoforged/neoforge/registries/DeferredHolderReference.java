package cn.neoforged.neoforge.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * 兼容层：带键的延迟注册持有器视图。
 *
 * <p>NeoForge 的 {@code DeferredHolder#asRegistryHolder()} 在注册完成前也会保留键，
 * 而 {@link Holder#direct} 没有键；模组（例如 Mantle 的流体包装）会在类初始化阶段读取该键，
 * 因此这里提供一个按键创建、访问时惰性绑定值的 {@link Holder.Reference}。</p>
 */
final class DeferredHolderReference<T> extends Holder.Reference<T> {
  private static final HolderOwner<Object> OWNER = new HolderOwner<>() {
    @Override
    public boolean canSerialize(HolderOwner<Object> owner) {
      return true;
    }
  };

  private final Supplier<? extends T> supplier;

  DeferredHolderReference(ResourceKey<T> key, Supplier<? extends T> supplier) {
    super(Type.STAND_ALONE, owner(), key, null);
    this.supplier = supplier;
  }

  @SuppressWarnings("unchecked")
  private static <T> HolderOwner<T> owner() {
    return (HolderOwner<T>) OWNER;
  }

  @Override
  public T value() {
    if (!super.isBound()) {
      bindValue(supplier.get());
    }
    return super.value();
  }

  @Override
  public boolean isBound() {
    try {
      value();
      return true;
    } catch (RuntimeException exception) {
      return false;
    }
  }
}
