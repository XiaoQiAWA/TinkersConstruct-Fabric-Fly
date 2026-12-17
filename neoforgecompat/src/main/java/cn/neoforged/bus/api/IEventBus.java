package cn.neoforged.bus.api;

import java.util.function.Consumer;

/** NeoForge 兼容层：最小事件总线接口。 */
public interface IEventBus {
  <T extends Event> void addListener(Consumer<T> consumer);

  <T extends Event> void addListener(EventPriority priority, Consumer<T> consumer);

  <T extends Event> void addListener(EventPriority priority, boolean receiveCancelled, Consumer<T> consumer);

  <T extends Event> void addListener(EventPriority priority, boolean receiveCancelled, Class<T> eventType, Consumer<T> consumer);

  <T extends Event> void addListener(Class<T> eventType, Consumer<T> consumer);

  void register(Object target);

  <T extends Event> T post(T event);
}
