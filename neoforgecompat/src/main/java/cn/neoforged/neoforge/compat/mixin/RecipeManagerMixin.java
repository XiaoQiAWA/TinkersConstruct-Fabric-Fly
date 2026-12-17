package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import cn.neoforged.neoforge.common.extensions.IRecipeManagerExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** 暴露配方管理器的完整配方表。 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin implements IRecipeManagerExtension {
  @Shadow
  @Final
  private RecipeMap recipes;

  @Override
  public RecipeMap recipeMap() {
    return this.recipes;
  }
}
