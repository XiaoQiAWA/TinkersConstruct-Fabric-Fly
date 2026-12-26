package cn.neoforged.neoforge.internal;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import cn.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** 兼容层：保存 {@code ModifyDefaultComponentsEvent} 收集到的物品默认组件修改，并在构建默认组件时应用。 */
public final class DataComponentModifiers {
  private static final Map<Item, ModifyDefaultComponentsEvent.Initializer> MODIFIERS_BY_ITEM = new HashMap<>();
  private static final List<Pair<ModifyDefaultComponentsEvent.ItemWithComponentsPredicate, ModifyDefaultComponentsEvent.Initializer>> MODIFIERS_BY_PREDICATE =
      new ArrayList<>();
  private static boolean fired;

  private DataComponentModifiers() {
  }

  public static void init() {
    if (fired) {
      return;
    }
    fired = true;
    NeoForgeRegistrationBridge.post(new ModifyDefaultComponentsEvent(MODIFIERS_BY_ITEM, MODIFIERS_BY_PREDICATE));
  }

  public static void apply(HolderLookup.Provider context, Item item, DataComponentMap.Builder builder) {
    var modifier = MODIFIERS_BY_ITEM.get(item);
    if (modifier != null) {
      modifier.run(builder, context, item);
    }
    // 兼容层 Mixin 让 Builder 实现了 DataComponentGetter（对应 NeoForge 对 DataComponentMap.Builder 的补丁）
    net.minecraft.core.component.DataComponentGetter view =
        (net.minecraft.core.component.DataComponentGetter) (Object) builder;
    for (var pair : MODIFIERS_BY_PREDICATE) {
      if (pair.getFirst().test(item, view)) {
        pair.getSecond().run(builder, context, item);
      }
    }
  }
}
