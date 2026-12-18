package cn.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import cn.neoforged.bus.api.IEventBus;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NeoForge 兼容层：延迟注册器。
 *
 * <p>在 Fabric 上以“首次需要或显式注册时立即写入注册表”的方式模拟 NeoForge 的延迟注册语义。
 * 适用于原版注册表以及 NeoForge 自定义数据包注册表（通过 {@link CustomRegistries}）。</p>
 */
public class DeferredRegister<T> {
  /** 所有实例，按注册表键索引，用于按需触发注册。 */
  private static final Map<ResourceKey<?>, List<DeferredRegister<?>>> ALL = new HashMap<>();
  /** 正在执行注册的注册表键，防止循环触发。 */
  private static final Set<ResourceKey<?>> FLUSHING = new HashSet<>();

  private final ResourceKey<? extends Registry<T>> registryKey;
  private final String modid;
  private final List<Entry<T>> entries = new ArrayList<>();
  private final Map<Identifier, Identifier> aliases = new HashMap<>();
  private boolean registered;
  /** 是否已通过 {@code register(IEventBus)} 接入事件总线（NeoForge 中未接入的注册器不会写入注册表） */
  private boolean attached;

  protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String modid) {
    this.registryKey = registryKey;
    this.modid = modid;
    synchronized (ALL) {
      ALL.computeIfAbsent(registryKey, key -> new ArrayList<>()).add(this);
    }
  }

  public static <B> DeferredRegister<B> create(ResourceKey<? extends Registry<B>> registryKey, String modid) {
    return new DeferredRegister<>(registryKey, modid);
  }

  public static <B> DeferredRegister<B> create(Registry<B> registry, String modid) {
    return create(registry.key(), modid);
  }

  public static DeferredRegister<Item> createItems(String modid) {
    return create(Registries.ITEM, modid);
  }

  public static DeferredRegister<Block> createBlocks(String modid) {
    return create(Registries.BLOCK, modid);
  }

  public static DeferredRegister<EntityType<?>> createEntities(String modid) {
    return create(Registries.ENTITY_TYPE, modid);
  }

  public String getNamespace() {
    return modid;
  }

  public ResourceKey<? extends Registry<T>> getRegistryKey() {
    return registryKey;
  }

  public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
    ResourceKey<I> key = createKey(name);
    DeferredHolder<T, I> holder = createHolder(registryKey, key.identifier());
    holder.bind(supplier);
    entries.add(new Entry<>(holder, holder.getId(), supplier));
    return holder;
  }

  /** 使用完整标识符注册（NeoForge 的 {@code minecraft:milk} 之类的固定命名空间条目）。 */
  @SuppressWarnings("unchecked")
  public <I extends T> DeferredHolder<T, I> register(Identifier id, Supplier<? extends I> supplier) {
    DeferredHolder<T, I> holder = createHolder(registryKey, id);
    holder.bind(supplier);
    entries.add(new Entry<>(holder, holder.getId(), supplier));
    return holder;
  }

  @SuppressWarnings("unchecked")
  private <I extends T> ResourceKey<I> createKey(String name) {
    return ResourceKey.create((ResourceKey) registryKey, Identifier.fromNamespaceAndPath(modid, name));
  }

  /** 创建持有者，允许子类替换为更具体的实现。 */
  @SuppressWarnings("unchecked")
  protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey, Identifier key) {
    return (DeferredHolder<T, I>) new DeferredHolder<>(registryKey, ResourceKey.create((ResourceKey) registryKey, key));
  }

  public <I extends T> DeferredHolder<T, I> register(String name, Function<Identifier, ? extends I> factory) {
    Identifier id = Identifier.fromNamespaceAndPath(modid, name);
    return register(name, () -> factory.apply(id));
  }

  public void addAlias(Identifier from, Identifier to) {
    aliases.put(from, to);
  }

  /** 兼容 NeoForge：注册到事件总线时记录总线，实际写入由启动期桥接完成。 */
  public void register(IEventBus bus) {
    attached = true;
    NeoForgeRegistrationBridge.setModBus(bus);
  }

  /** 立即完成本注册器内所有条目。 */
  public void flush() {
    attached = true;
    flushInto(null);
  }

  /**
   * 将本注册器内所有条目写入注册表。
   *
   * @param root 启动期的根注册表，用于解析尚未冻结的子注册表；为 null 时退回内置注册表
   */
  @SuppressWarnings({"unchecked", "rawtypes"})
  synchronized void flushInto(@Nullable Registry<? extends Registry<?>> root) {
    if (registered || !attached) {
      return;
    }
    synchronized (FLUSHING) {
      if (FLUSHING.contains(registryKey)) {
        return;
      }
      FLUSHING.add(registryKey);
    }
    try {
      Registry<T> registry = null;
      if (root != null) {
        Optional<?> value = root.getOptional((ResourceKey) registryKey);
        registry = (Registry<T>) value.orElse(null);
        if (registry == null) {
          // 该根注册表不包含此注册表键（例如服务端根遇到客户端注册表），留待对应根处理
          return;
        }
      }
      if (registry == null) {
        registry = lookupRegistry(registryKey).orElse(null);
      }
      for (Entry<T> entry : entries) {
        T value = entry.supplier().get();
        if (value == null) {
          throw new IllegalStateException("Deferred supplier for " + entry.id() + " returned null");
        }
        entry.holder().setValueUnchecked(value);
        registerIntoSynchedData(registryKey, value);
        if (registry != null) {
          try {
            Registry.register(registry, entry.id(), value);
          } catch (IllegalStateException frozen) {
            // 注册表已冻结（模组初始化晚于原版启动），退化为本地存储
            CustomRegistries.register(registryKey, entry.id(), value);
          }
        } else {
          CustomRegistries.register(registryKey, entry.id(), value);
        }
      }
      registered = true;
    } finally {
      synchronized (FLUSHING) {
        FLUSHING.remove(registryKey);
      }
    }
  }

  /**
   * NeoForge 在注册 {@code entity_data_serializers} 条目时会同步写入原版的可同步数据序列化器列表。
   *
   * <p>Fabric 没有这一步，若不补上，实体在 {@code SynchedEntityData.Builder#define} 时会因为
   * 序列化器未注册而抛出 {@code IllegalArgumentException}（例如液体加农炮发射的弹射物）。</p>
   */
  private static void registerIntoSynchedData(ResourceKey<?> registryKey, Object value) {
    if (registryKey.equals(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS)
        && value instanceof net.minecraft.network.syncher.EntityDataSerializer<?> serializer) {
      net.minecraft.network.syncher.EntityDataSerializers.registerSerializer(serializer);
    }
  }

  /** 启动期冻结前刷新所有注册器。 */
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void flushAll(@Nullable Registry<? extends Registry<?>> root) {    List<DeferredRegister<?>> registers = new ArrayList<>();
    synchronized (ALL) {
      for (List<DeferredRegister<?>> list : ALL.values()) {
        registers.addAll(list);
      }
    }
    for (DeferredRegister<?> register : registers) {
      register.flushInto(root);
    }
  }

  @SuppressWarnings("unchecked")
  static <R> Optional<Registry<R>> lookupRegistry(ResourceKey<? extends Registry<R>> registryKey) {
    Registry<?> root = BuiltInRegistries.REGISTRY;
    Optional<?> value = root.getOptional((ResourceKey) registryKey);
    return Optional.ofNullable((Registry<R>) value.orElse(null));
  }

  @SuppressWarnings("unchecked")
  static <R> void flushFor(ResourceKey<? extends Registry<R>> registryKey) {
    List<DeferredRegister<?>> registers;
    synchronized (ALL) {
      registers = List.copyOf(ALL.getOrDefault(registryKey, List.of()));
    }
    for (DeferredRegister<?> register : registers) {
      // 只刷新已接入总线的注册器，未接入的保持 NeoForge 的“不注册”语义
      register.flushInto(null);
    }
  }

  @SuppressWarnings("unchecked")
  static boolean isRegistered(ResourceKey<?> registryKey, ResourceKey<?> id) {
    Optional<Registry<Object>> registry = lookupRegistry((ResourceKey<? extends Registry<Object>>) registryKey);
    return registry.isPresent() && registry.get().containsKey(id.identifier());
  }

  private static final class Entry<T> {
    private final DeferredHolder<T, ? extends T> holder;
    private final Identifier id;
    private final Supplier<? extends T> supplier;

    private Entry(DeferredHolder<T, ? extends T> holder, Identifier id, Supplier<? extends T> supplier) {
      this.holder = holder;
      this.id = id;
      this.supplier = supplier;
    }

    DeferredHolder<T, ? extends T> holder() {
      return holder;
    }

    Identifier id() {
      return id;
    }

    Supplier<? extends T> supplier() {
      return supplier;
    }
  }

  /** 数据组件类型的专用注册器。 */
  public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
    protected DataComponents(ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, String modid) {
      super(registryKey, modid);
    }

    /** 使用构建器注册数据组件类型。 */
    public <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> registerComponentType(
        String name, java.util.function.UnaryOperator<DataComponentType.Builder<T>> builder) {
      @SuppressWarnings({"unchecked", "rawtypes"})
      DeferredHolder<DataComponentType<?>, DataComponentType<T>> holder =
          (DeferredHolder) register(name, () -> builder.apply(DataComponentType.builder()).build());
      return holder;
    }
  }
}
