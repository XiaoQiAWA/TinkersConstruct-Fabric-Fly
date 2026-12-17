package cn.neoforged.bus.api;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * NeoForge 兼容层：可取消事件。
 *
 * <p>由于事件类型是普通类（无法为每个事件补字段），取消状态以弱引用表保存，
 * 事件对象被回收后自动清理。</p>
 */
public interface ICancellableEvent {
  Map<ICancellableEvent, Boolean> CANCELED_EVENTS = Collections.synchronizedMap(new WeakHashMap<>());

  default void setCanceled(boolean canceled) {
    if (canceled) {
      CANCELED_EVENTS.put(this, Boolean.TRUE);
    } else {
      CANCELED_EVENTS.remove(this);
    }
  }

  default boolean isCanceled() {
    return CANCELED_EVENTS.containsKey(this);
  }
}
