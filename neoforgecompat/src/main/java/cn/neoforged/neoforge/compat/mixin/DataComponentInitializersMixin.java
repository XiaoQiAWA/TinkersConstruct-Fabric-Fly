package cn.neoforged.neoforge.compat.mixin;

import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import cn.neoforged.neoforge.internal.DataComponentModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 兼容层：在物品默认组件构建前应用 {@code ModifyDefaultComponentsEvent} 的修改。 */
@Mixin(DataComponentInitializers.class)
public abstract class DataComponentInitializersMixin {
  @SuppressWarnings("unchecked")
  @Inject(method = "runInitializers", at = @At("RETURN"))
  private void neocompat$applyDefaultComponentModifiers(HolderLookup.Provider context,
                                                        CallbackInfoReturnable<Map<ResourceKey<?>, DataComponentMap.Builder>> cir) {
    Map<ResourceKey<?>, DataComponentMap.Builder> results = cir.getReturnValue();
    if (results == null || results.isEmpty()) {
      return;
    }
    HolderLookup.RegistryLookup<Item> items = context.lookupOrThrow(Registries.ITEM);
    for (Map.Entry<ResourceKey<?>, DataComponentMap.Builder> entry : results.entrySet()) {
      ResourceKey<?> key = entry.getKey();
      if (key.isFor(Registries.ITEM)) {
        Holder.Reference<Item> item = items.getOrThrow((ResourceKey<Item>) key);
        DataComponentModifiers.apply(context, item.value(), entry.getValue());
      }
    }
  }
}
