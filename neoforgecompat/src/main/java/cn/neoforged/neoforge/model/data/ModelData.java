package cn.neoforged.neoforge.model.data;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * NeoForge 兼容层：传递给方块模型的数据容器。
 *
 * <p>存入的对象必须是不可变或线程安全的，模型烘焙可能在其他线程读取。</p>
 */
public final class ModelData {
  public static final ModelData EMPTY = new ModelData(Map.of());

  private final Map<ModelProperty<?>, Object> properties;

  private ModelData(Map<ModelProperty<?>, Object> properties) {
    this.properties = properties;
  }

  public Set<ModelProperty<?>> getProperties() {
    return Collections.unmodifiableSet(properties.keySet());
  }

  public boolean has(ModelProperty<?> property) {
    return properties.containsKey(property);
  }

  @Nullable
  @SuppressWarnings("unchecked")
  public <T> T get(ModelProperty<T> property) {
    return (T) properties.get(property);
  }

  public Builder derive() {
    return new Builder(this);
  }

  public static Builder builder() {
    return new Builder(null);
  }

  public static <T> ModelData of(ModelProperty<T> property, T value) {
    if (!property.test(value)) {
      throw new IllegalStateException("The provided value is invalid for this property.");
    }
    Map<ModelProperty<?>, Object> map = new IdentityHashMap<>(1);
    map.put(property, value);
    return new ModelData(map);
  }

  public static final class Builder {
    private final Map<ModelProperty<?>, Object> properties;

    private Builder(@Nullable ModelData parent) {
      properties = parent == null ? new IdentityHashMap<>() : new IdentityHashMap<>(parent.properties);
    }

    public <T> Builder with(ModelProperty<T> property, T value) {
      if (!property.test(value)) {
        throw new IllegalStateException("The provided value is invalid for this property.");
      }
      properties.put(property, value);
      return this;
    }

    public ModelData build() {
      return properties.isEmpty() ? EMPTY : new ModelData(new LinkedHashMap<>(properties));
    }
  }
}
