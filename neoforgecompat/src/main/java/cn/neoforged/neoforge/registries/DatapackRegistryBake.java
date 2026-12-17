package cn.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import cn.neoforged.neoforge.registries.callback.BakeCallback;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 兼容层：数据包注册表的烘焙回调登记表。
 *
 * <p>Fabric 的动态注册表没有 NeoForge 的 {@code onBake} 回调，这里记录每个注册表的回调，
 * 并在 {@code MappedRegistry.freeze()} 时按注册表键触发。</p>
 */
public final class DatapackRegistryBake {
  private static final Map<ResourceKey<?>, List<BakeCallback<?>>> CALLBACKS = new ConcurrentHashMap<>();

  private DatapackRegistryBake() {
  }

  /** 登记某个注册表的烘焙回调。 */
  public static <T> void record(ResourceKey<? extends Registry<T>> key, Collection<? extends BakeCallback<?>> callbacks) {
    if (callbacks.isEmpty()) {
      return;
    }
    CALLBACKS.put(key, new ArrayList<>(callbacks));
  }

  /** 当注册表冻结时触发已登记的回调。 */
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void bake(Registry<?> registry, ResourceKey<?> key) {
    List<BakeCallback<?>> callbacks = CALLBACKS.get(key);
    if (callbacks == null) {
      return;
    }
    for (BakeCallback callback : callbacks) {
      callback.onBake(registry);
    }
  }
}
