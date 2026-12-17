package cn.neoforged.neoforge.common;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;

/** NeoForge 兼容层：可变数据组件持有者。 */
public interface MutableDataComponentHolder extends DataComponentHolder {
  <T> T set(DataComponentType<T> type, T value);

  <T> T remove(DataComponentType<? extends T> type);

  void applyComponents(DataComponentPatch patch);

  void applyComponents(DataComponentMap components);
}
