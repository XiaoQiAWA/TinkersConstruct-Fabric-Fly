package cn.neoforged.neoforge.event;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import cn.neoforged.bus.api.Event;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * NeoForge 兼容层：重载监听器注册事件基类。
 *
 * <p>Fabric 侧由 {@code ReloadListenerRegistrar} 在资源管理器创建前桥接。</p>
 */
public abstract class SortedReloadListenerEvent extends Event {
  private final Map<Identifier, PreparableReloadListener> registry = new LinkedHashMap<>();
  private final java.util.List<String> dependencies = new java.util.ArrayList<>();

  protected SortedReloadListenerEvent() {
  }

  public void addListener(Identifier key, PreparableReloadListener listener) {
    if (registry.containsKey(key)) {
      throw new IllegalArgumentException("Attempted to register two reload listeners for the same key: " + key);
    }
    registry.put(key, listener);
  }

  /**
   * 兼容层：声明监听器之间的顺序依赖。
   *
   * <p>Fabric 侧按注册顺序执行，这里只记录依赖以保证 API 可用。</p>
   */
  public void addDependency(Identifier first, Identifier second) {
    dependencies.add(first + " -> " + second);
  }

  public java.util.List<String> getDependencies() {
    return java.util.Collections.unmodifiableList(dependencies);
  }

  public Map<Identifier, PreparableReloadListener> getRegistry() {
    return Collections.unmodifiableMap(registry);
  }
}
