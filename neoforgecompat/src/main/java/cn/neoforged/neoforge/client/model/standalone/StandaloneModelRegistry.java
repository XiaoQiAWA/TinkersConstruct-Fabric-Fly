package cn.neoforged.neoforge.client.model.standalone;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** NeoForge 兼容层：已烘焙独立模型的存储。 */
public final class StandaloneModelRegistry {
  private static final Map<StandaloneModelKey<?>, Object> BAKED = new ConcurrentHashMap<>();

  public static <T> void put(StandaloneModelKey<T> key, T model) {
    BAKED.put(key, model);
  }

  @Nullable
  @SuppressWarnings("unchecked")
  public static <T> T get(StandaloneModelKey<T> key) {
    return (T) BAKED.get(key);
  }

  public static void clear() {
    BAKED.clear();
  }

  private StandaloneModelRegistry() {
  }
}
