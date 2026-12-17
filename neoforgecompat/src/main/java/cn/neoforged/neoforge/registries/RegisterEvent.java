package cn.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import cn.neoforged.bus.api.Event;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** NeoForge 兼容层：注册事件。 */
public class RegisterEvent extends Event {
  private static final org.apache.logging.log4j.Logger LOGGER = org.apache.logging.log4j.LogManager.getLogger("NeoForgeCompat/Registration");
  private final ResourceKey<? extends Registry<?>> registryKey;
  @Nullable
  private final Registry<?> target;

  public RegisterEvent(ResourceKey<? extends Registry<?>> registryKey) {
    this(registryKey, null);
  }

  public RegisterEvent(ResourceKey<? extends Registry<?>> registryKey, @Nullable Registry<?> target) {
    this.registryKey = registryKey;
    this.target = target;
  }

  public ResourceKey<? extends Registry<?>> getRegistryKey() {
    return registryKey;
  }

  /** 当前事件对应的注册表，无法解析时为 {@code null}。 */
  @Nullable
  @SuppressWarnings({"unchecked", "rawtypes"})
  public Registry<?> getRegistry() {
    if (target != null) {
      return target;
    }
    return (Registry<?>) DeferredRegister.lookupRegistry((ResourceKey) registryKey).orElse(null);
  }

  @SuppressWarnings("unchecked")
  public <T> Registry<T> getRegistry(ResourceKey<? extends Registry<T>> key) {
    if (target != null && key.equals(registryKey)) {
      return (Registry<T>) target;
    }
    return DeferredRegister.lookupRegistry(key)
      .orElseThrow(() -> new IllegalStateException("No vanilla registry available for " + key.identifier()));
  }

  /** 注册表键匹配时，用注册助手批量注册对象。 */
  public <T> void register(ResourceKey<? extends Registry<T>> key, Consumer<RegisterHelper<T>> consumer) {
    if (!key.equals(registryKey)) {
      return;
    }
    consumer.accept(this::registerByName);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private <T> void registerByName(Identifier id, T value) {
    Registry<T> registry = target != null
      ? (Registry<T>) target
      : (Registry<T>) DeferredRegister.lookupRegistry((ResourceKey) registryKey).orElse(null);
    if (registry != null) {
      try {
        Registry.register(registry, id, value);
        return;
      } catch (IllegalStateException frozen) {
        // 注册表已冻结，退化为本地存储；重复键/重复值则必须暴露出来，否则会静默丢失
        logDuplicate(id, frozen);
      }
    }
    CustomRegistries.register((ResourceKey) registryKey, id, value);
  }

  public <T> void register(ResourceKey<? extends Registry<T>> key, Identifier id, Supplier<T> supplier) {
    register(key, ResourceKey.create(key, id), supplier);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public <T> void register(ResourceKey<? extends Registry<T>> key, ResourceKey<T> id, Supplier<T> supplier) {
    T value = supplier.get();
    Registry<T> registry = target != null && key.equals(registryKey)
      ? (Registry<T>) target
      : DeferredRegister.lookupRegistry(key).orElse(null);
    if (registry != null) {
      try {
        Registry.register(registry, id.identifier(), value);
        return;
      } catch (IllegalStateException frozen) {
        // 注册表已冻结，退化为本地存储；重复键/重复值则必须暴露出来，否则会静默丢失
        logDuplicate(id.identifier(), frozen);
      }
    }
    CustomRegistries.register(key, id.identifier(), value);
  }

  /** 重复键/重复值属于真实错误，日志里必须出现，否则只表现为资源加载失败。 */
  private static void logDuplicate(Identifier id, IllegalStateException exception) {
    String message = exception.getMessage();
    if (message != null && message.startsWith("Adding duplicate")) {
      LOGGER.error("Failed to register {}: {}", id, message, exception);
    }
  }

  /** 批量注册助手。 */
  @FunctionalInterface
  public interface RegisterHelper<T> {
    /** 使用资源键注册。 */
    default void register(ResourceKey<T> key, T value) {
      register(key.identifier(), value);
    }

    /** 使用标识符注册。 */
    void register(Identifier name, T value);
  }
}
