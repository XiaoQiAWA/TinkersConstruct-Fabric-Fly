package cn.neoforged.neoforge.common.crafting;

import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;

/** NeoForge 兼容层：自定义配料的查询与类型解析。 */
public final class CustomIngredients {
  private CustomIngredients() {
  }

  /** 获取原版配料承载的自定义配料，非自定义配料返回 null。 */
  public static ICustomIngredient get(Ingredient ingredient) {
    return ingredient instanceof CustomIngredientImpl impl ? impl.custom() : null;
  }

  /** 获取原版配料的 HolderSet；自定义配料会抛出异常。 */
  public static HolderSet<Item> values(Ingredient ingredient) {
    if (get(ingredient) != null) {
      throw new IllegalStateException("Cannot retrieve values from custom ingredient!");
    }
    return ingredient.values;
  }

  @SuppressWarnings("unchecked")
  public static IngredientType<?> typeById(Identifier id) {
    return CustomRegistries.<IngredientType<?>>get(NeoForgeRegistries.Keys.INGREDIENT_TYPES, id).orElse(null);
  }

  public static Identifier idForType(IngredientType<?> type) {
    for (Map.Entry<Identifier, IngredientType<?>> entry : CustomRegistries.<IngredientType<?>>values(NeoForgeRegistries.Keys.INGREDIENT_TYPES).entrySet()) {
      if (entry.getValue() == type) {
        return entry.getKey();
      }
    }
    return null;
  }
}
