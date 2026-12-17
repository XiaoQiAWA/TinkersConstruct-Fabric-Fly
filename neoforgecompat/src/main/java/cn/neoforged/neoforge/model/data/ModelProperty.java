package cn.neoforged.neoforge.model.data;

import java.util.function.Predicate;

/**
 * NeoForge 兼容层：方块模型数据属性。
 *
 * @see ModelData
 */
public class ModelProperty<T> implements Predicate<T> {
  private final Predicate<T> predicate;

  public ModelProperty() {
    this(value -> true);
  }

  public ModelProperty(Predicate<T> predicate) {
    this.predicate = predicate;
  }

  @Override
  public boolean test(T value) {
    return predicate.test(value);
  }
}
