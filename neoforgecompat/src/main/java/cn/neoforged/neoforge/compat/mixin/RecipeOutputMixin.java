package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.data.recipes.RecipeOutput;
import cn.neoforged.neoforge.common.extensions.IRecipeOutputExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给配方输出补上 NeoForge 的条件重载。 */
@Mixin(RecipeOutput.class)
public interface RecipeOutputMixin extends IRecipeOutputExtension {
}
