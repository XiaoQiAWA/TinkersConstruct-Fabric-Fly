package cn.neoforged.neoforge.compat.mixin;

import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import cn.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** 兼容层：让 {@code DataComponentMap.Builder} 支持读取已设置的组件，供 {@link ModifyDefaultComponentsEvent} 谓词判断。 */
@Mixin(DataComponentMap.Builder.class)
public abstract class DataComponentMapBuilderMixin implements DataComponentGetter {
  @Shadow
  @Final
  private Reference2ObjectMap<DataComponentType<?>, Object> map;

  @Override
  @SuppressWarnings("unchecked")
  public <T> @Nullable T get(DataComponentType<? extends T> type) {
    return (T) this.map.get(type);
  }
}
