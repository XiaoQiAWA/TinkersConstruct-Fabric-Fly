package slimeknights.mantle.fabric.extensions;

import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import cn.neoforged.neoforge.common.crafting.CustomIngredients;
import cn.neoforged.neoforge.common.crafting.ICustomIngredient;

import javax.annotation.Nullable;

/**
 * 注入到原版 {@link Ingredient} 的扩展接口，提供 NeoForge 的自定义配料查询。
 *
 * <p>Fabric 的 {@code FabricIngredient} 已提供同名 {@code getCustomIngredient}，为避免
 * 默认方法冲突，这里只保留不冲突的便捷方法；读取自定义配料请用
 * {@link CustomIngredients#get(Ingredient)}。</p>
 */
public interface IIngredientExtension {
  default boolean isCustom() {
    return CustomIngredients.get((Ingredient) (Object) this) != null;
  }

  default boolean isSimple() {
    ICustomIngredient custom = CustomIngredients.get((Ingredient) (Object) this);
    return custom == null || custom.isSimple();
  }

  default HolderSet<Item> getValues() {
    Ingredient self = (Ingredient) (Object) this;
    if (isCustom()) {
      throw new IllegalStateException("Cannot retrieve values from custom ingredient!");
    }
    return self.values;
  }
}
