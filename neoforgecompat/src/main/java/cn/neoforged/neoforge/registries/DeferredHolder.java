package cn.neoforged.neoforge.registries;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import com.mojang.datafixers.util.Either;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * NeoForge 兼容层：延迟注册对象。
 *
 * <p>26.4 的 {@link Holder} 是密封接口，但允许继承 {@link Holder.Reference}，
 * 因此这里直接继承它，从而可以像 NeoForge 一样把延迟注册器当作 {@code Holder} 使用。</p>
 */
public class DeferredHolder<R, T extends R> extends Holder.Reference<R> implements Supplier<T> {
  private static final HolderOwner<Object> OWNER = new HolderOwner<>() {
    @Override
    public boolean canSerialize(HolderOwner<Object> owner) {
      return true;
    }
  };

  private final ResourceKey<? extends Registry<R>> registryKey;
  private final ResourceKey<T> key;
  private Supplier<? extends T> supplier;
  private T value;

  @SuppressWarnings("unchecked")
  protected DeferredHolder(ResourceKey<? extends Registry<R>> registryKey, ResourceKey<? extends R> key) {
    super(Type.STAND_ALONE, owner(), (ResourceKey<R>) key, null);
    this.registryKey = registryKey;
    this.key = (ResourceKey<T>) key;
  }

  @SuppressWarnings("unchecked")
  private static <R> HolderOwner<R> owner() {
    return (HolderOwner<R>) OWNER;
  }

  public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registryKey, ResourceKey<T> key) {
    return new DeferredHolder<>(registryKey, key);
  }

  public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registryKey, Identifier id) {
    @SuppressWarnings({"unchecked", "rawtypes"})
    ResourceKey<T> resourceKey = ResourceKey.create((ResourceKey) registryKey, id);
    return new DeferredHolder<>(registryKey, resourceKey);
  }

  <I extends T> void bind(Supplier<? extends I> supplier) {
    this.supplier = supplier;
  }

  void setValue(T value) {
    this.value = value;
    this.supplier = null;
    bindValue(value);
  }

  /** 供注册器使用：绕过泛型约束写入值。 */
  @SuppressWarnings("unchecked")
  void setValueUnchecked(Object value) {
    setValue((T) value);
  }

  public Identifier getId() {
    return key.identifier();
  }

  @Override
  public ResourceKey<R> key() {
    @SuppressWarnings("unchecked")
    ResourceKey<R> resourceKey = (ResourceKey<R>) key;
    return resourceKey;
  }

  /** NeoForge 风格：注册键（注册表元素类型）。 */
  public ResourceKey<T> getKey() {
    return key;
  }

  @Override
  public T get() {
    if (value == null) {
      if (supplier != null) {
        DeferredRegister.flushFor(registryKey);
      }
      if (value == null) {
        throw new IllegalStateException("Registry entry not present: " + key.identifier());
      }
    }
    return value;
  }

  @Override
  public boolean isBound() {
    return value != null || DeferredRegister.isRegistered(registryKey, key);
  }

  /** NeoForge 风格：返回底层 Holder。 */
  public Holder<R> getDelegate() {
    return this;
  }

  /** NeoForge 风格：与 {@link #get()} 等价。 */
  @Override
  public R value() {
    return get();
  }

  /** 返回底层的注册表 Holder 视图（按注册表元素类型）。 */
  public Holder<R> asRegistryHolder() {
    return this;
  }

  /** 返回底层的注册表 Holder 视图。 */
  @SuppressWarnings("unchecked")
  public Holder<T> asHolder() {
    return (Holder<T>) this;
  }

  @Override
  public boolean is(Identifier id) {
    return getKey().identifier().equals(id);
  }

  @Override
  public boolean is(ResourceKey<R> resourceKey) {
    return key().equals(resourceKey);
  }

  @Override
  public boolean is(Predicate<ResourceKey<R>> predicate) {
    return predicate.test(key());
  }

  @Override
  public boolean is(Holder<R> holder) {
    return holder.unwrapKey().map(key()::equals).orElseGet(() -> holder.value() == value());
  }

  @Override
  public boolean is(TagKey<R> tag) {
    return tags().anyMatch(tag::equals);
  }

  @Override
  public Either<ResourceKey<R>, R> unwrap() {
    return Either.left(key());
  }

  @Override
  public Optional<ResourceKey<R>> unwrapKey() {
    return Optional.of(key());
  }

  @Override
  public Kind kind() {
    return Kind.REFERENCE;
  }

  @Override
  public DataComponentMap components() {
    return isBound() ? super.components() : DataComponentMap.EMPTY;
  }

  @Override
  public String toString() {
    return "DeferredHolder{" + key.identifier() + "}";
  }
}
