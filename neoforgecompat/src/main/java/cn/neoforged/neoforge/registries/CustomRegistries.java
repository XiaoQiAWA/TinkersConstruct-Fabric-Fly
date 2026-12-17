package cn.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * NeoForge 兼容层：NeoForge 自定义注册表（数据包注册表）的本地存储。
 *
 * <p>Fabric 没有对应的数据包注册表扩展点，这里用普通映射保存，
 * 使条件编解码器、附件类型等注册行为保持可用。</p>
 */
public final class CustomRegistries {
  private static final Map<ResourceKey<?>, Map<Identifier, Object>> REGISTRIES = new LinkedHashMap<>();

  private CustomRegistries() {
  }

  public static synchronized <T> void register(ResourceKey<? extends Registry<T>> registryKey, Identifier id, T value) {
    REGISTRIES.computeIfAbsent(registryKey, key -> new LinkedHashMap<>()).put(id, value);
  }

  @SuppressWarnings("unchecked")
  public static synchronized <T> Optional<T> get(ResourceKey<? extends Registry<T>> registryKey, Identifier id) {
    Map<Identifier, Object> registry = REGISTRIES.get(registryKey);
    return registry == null ? Optional.empty() : Optional.ofNullable((T) registry.get(id));
  }

  @SuppressWarnings("unchecked")
  public static synchronized <T> Optional<T> get(ResourceKey<? extends Registry<T>> registryKey, ResourceKey<T> id) {
    return get(registryKey, id.identifier());
  }

  @SuppressWarnings("unchecked")
  public static synchronized <T> Map<Identifier, T> values(ResourceKey<? extends Registry<T>> registryKey) {
    Map<Identifier, Object> registry = REGISTRIES.get(registryKey);
    if (registry == null) {
      return Map.of();
    }
    return (Map<Identifier, T>) (Map<?, ?>) Map.copyOf(registry);
  }
}
