package cn.neoforged.bus.api;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * NeoForge 兼容层：轻量事件总线实现。
 *
 * <p>仅实现 Mantle 及依赖模组所需的语义：按优先级分发、{@link SubscribeEvent} 方法扫描。
 * 可取消事件通过 {@link ICancellableEvent} 表示。</p>
 */
public class EventBus implements IEventBus {
  private final List<Listener<?>> listeners = new CopyOnWriteArrayList<>();

  @Override
  public <T extends Event> void addListener(Consumer<T> consumer) {
    addUntyped(EventPriority.NORMAL, false, consumer);
  }

  @Override
  public <T extends Event> void addListener(EventPriority priority, Consumer<T> consumer) {
    addUntyped(priority, false, consumer);
  }

  @Override
  public <T extends Event> void addListener(EventPriority priority, boolean receiveCancelled, Consumer<T> consumer) {
    addUntyped(priority, receiveCancelled, consumer);
  }

  /**
   * 处理方法引用形式的监听器：运行时无法得知泛型参数，先按事件类型探测，
   * 命中后缓存判定结果，避免后续重复抛异常。
   */
  @SuppressWarnings("unchecked")
  private <T extends Event> void addUntyped(EventPriority priority, boolean receiveCancelled, Consumer<T> consumer) {
    java.util.Set<Class<?>> accepted = java.util.concurrent.ConcurrentHashMap.newKeySet();
    java.util.Set<Class<?>> rejected = java.util.concurrent.ConcurrentHashMap.newKeySet();
    add(Event.class, priority, receiveCancelled, event -> {
      Class<?> type = event.getClass();
      if (rejected.contains(type)) {
        return;
      }
      if (!accepted.contains(type)) {
        try {
          consumer.accept((T) event);
        } catch (ClassCastException e) {
          rejected.add(type);
          return;
        }
        accepted.add(type);
        return;
      }
      consumer.accept((T) event);
    });
  }

  @Override
  public <T extends Event> void addListener(EventPriority priority, boolean receiveCancelled, Class<T> eventType, Consumer<T> consumer) {
    add(eventType, priority, receiveCancelled, consumer);
  }

  @Override
  public <T extends Event> void addListener(Class<T> eventType, Consumer<T> consumer) {
    add(eventType, EventPriority.NORMAL, false, consumer);
  }

  private <T extends Event> void add(Class<T> eventType, EventPriority priority, boolean receiveCancelled, Consumer<T> consumer) {
    listeners.add(new Listener<>(eventType, priority, receiveCancelled, consumer));
    listeners.sort(Comparator.comparingInt(listener -> listener.priority().ordinal()));
  }

  @Override
  public void register(Object target) {
    Class<?> clazz = target instanceof Class<?> type ? type : target.getClass();
    Object instance = target instanceof Class<?> ? null : target;
    while (clazz != null && clazz != Object.class) {
      for (Method method : clazz.getDeclaredMethods()) {
        SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
        if (annotation == null || method.getParameterCount() != 1) {
          continue;
        }
        Class<?> parameter = method.getParameterTypes()[0];
        if (!Event.class.isAssignableFrom(parameter)) {
          continue;
        }
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<Event> eventType = (Class<Event>) parameter;
        add(eventType, annotation.priority(), annotation.receiveCancelled(), event -> invoke(method, instance, event));
      }
      clazz = clazz.getSuperclass();
    }
  }

  private static void invoke(Method method, Object target, Event event) {
    try {
      method.invoke(target, event);
    } catch (IllegalAccessException | InvocationTargetException e) {
      throw new RuntimeException("Failed to dispatch event " + event.getClass().getName(), e);
    }
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T extends Event> T post(T event) {
    boolean cancelled = event instanceof ICancellableEvent cancellable && cancellable.isCanceled();
    for (Listener<?> listener : listeners) {
      if (!listener.eventType().isInstance(event)) {
        continue;
      }
      if (cancelled && !listener.receiveCancelled()) {
        continue;
      }
      ((Listener<T>) listener).consumer().accept(event);
      cancelled = event instanceof ICancellableEvent cancellable && cancellable.isCanceled();
    }
    return event;
  }

  private record Listener<T extends Event>(Class<T> eventType, EventPriority priority, boolean receiveCancelled,
                                           Consumer<T> consumer) {
  }

  /** 调试辅助：当前监听器数量。 */
  public int size() {
    return listeners.size();
  }
}
