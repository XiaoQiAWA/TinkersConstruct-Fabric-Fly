package cn.neoforged.neoforge.capabilities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** NeoForge 兼容层：实体能力。 */
public final class EntityCapability<T, C> {
  private final String name;
  private final Map<EntityType<?>, List<ICapabilityProvider<Entity, C, T>>> providers = new ConcurrentHashMap<>();

  private EntityCapability(String name) {
    this.name = name;
  }

  public static <T, C> EntityCapability<T, C> create(String name) {
    return new EntityCapability<>(name);
  }

  public static <T> EntityCapability<T, Void> createVoid(String name, Class<? super T> type) {
    return new EntityCapability<>(name);
  }

  public static <T> EntityCapability<T, @Nullable Void> createVoid(net.minecraft.resources.Identifier name, Class<? super T> type) {
    return new EntityCapability<>(name.toString());
  }

  /** 为指定实体类型注册能力提供者。 */
  @SuppressWarnings("unchecked")
  public <E extends Entity> void register(EntityType<E> type, ICapabilityProvider<? super E, C, T> provider) {
    providers.computeIfAbsent(type, key -> new ArrayList<>())
      .add((entity, context) -> provider.getCapability((E) entity, context));
  }

  @Nullable
  public T getCapability(Entity entity, C context) {
    List<ICapabilityProvider<Entity, C, T>> list = providers.get(entity.getType());
    if (list == null) {
      return null;
    }
    for (ICapabilityProvider<Entity, C, T> provider : list) {
      T value = provider.getCapability(entity, context);
      if (value != null) {
        return value;
      }
    }
    return null;
  }
}
