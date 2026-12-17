package slimeknights.tconstruct.plugin.jei.util.manager;

import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.ingredients.IIngredientHelper;
import cn.neoforged.neoforge.fluids.FluidStack;
import slimeknights.mantle.plugin.jei.fluid.JeiFluidHelper;
import slimeknights.tconstruct.library.recipe.display.FilteredFluidRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Cache for searching for recipes from a list of {@link FilteredFluidRecipe}. */
public class FluidRecipeCache<T extends FilteredFluidRecipe> extends AbstractRecipeCache<T, IJeiFluidIngredient> {
  private final boolean output;
  public FluidRecipeCache(IIngredientHelper<IJeiFluidIngredient> helper, List<? extends T> recipes, boolean output) {
    super(helper, recipes);
    this.output = output;
  }

  @Override
  protected boolean matches(T recipe, Predicate<IJeiFluidIngredient> predicate) {
    return recipe.matchesFluid(stack -> predicate.test(JeiFluidHelper.of(stack)), this.output);
  }

  @Override
  public List<T> filterRecipes(IJeiFluidIngredient focus) {
    List<T> recipes = matchingRecipes(focus);
    if (recipes.isEmpty()) {
      return List.of();
    }
    FluidStack fluid = JeiFluidHelper.toStack(focus);
    List<T> filtered = new ArrayList<>(recipes.size());
    for (T recipe : recipes) {
      if (recipe.isVisibleFromFluid(fluid, output)) {
        filtered.add(recipe);
      }
    }
    return filtered;
  }
}
