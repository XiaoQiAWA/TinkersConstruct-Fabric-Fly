package slimeknights.mantle.mixin;

import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.mantle.fabric.extensions.IIngredientExtension;

/**
 * 让原版 {@link Ingredient} 在运行期实现 {@link IIngredientExtension}。
 *
 * <p>自定义配料的 {@code test/items/isEmpty/acceptsItem/display/getSingleItem} 委托
 * 已由 {@code cn.neoforged.neoforge.common.crafting.CustomIngredientImpl} 子类承担，
 * 这里只负责补上编译期注入的扩展接口。</p>
 */
@Mixin(Ingredient.class)
public abstract class IngredientMixin implements IIngredientExtension {
}
