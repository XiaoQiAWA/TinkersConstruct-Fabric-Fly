package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;

/**
 * 兼容层：注入到 {@link RecipeManager} 的 NeoForge 扩展。
 *
 * <p>由 {@code RecipeManagerMixin} 直接读取其内部的配方表。</p>
 */
public interface IRecipeManagerExtension {
  /** 完整配方表；运行期由 {@code RecipeManagerMixin} 覆盖。 */
  default RecipeMap recipeMap() {
    throw new AssertionError("Implemented in RecipeManagerMixin");
  }
}
