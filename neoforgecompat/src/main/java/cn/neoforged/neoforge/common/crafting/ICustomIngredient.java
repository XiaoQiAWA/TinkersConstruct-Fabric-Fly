package cn.neoforged.neoforge.common.crafting;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.List;
import java.util.stream.Stream;

/**
 * NeoForge 兼容层：自定义配料。
 *
 * <p>与原版 {@link Ingredient} 的桥接由 {@link CustomIngredientImpl} 承担：
 * 它是 {@code Ingredient} 的子类，把行为全部委托给本接口，
 * 因此不需要在解码阶段物化候选物品。</p>
 */
public interface ICustomIngredient {
  boolean test(ItemStack stack);

  Stream<Holder<Item>> items();

  boolean isSimple();

  IngredientType<?> getType();

  default SlotDisplay display() {
    List<SlotDisplay> displays = items()
      .map(holder -> (SlotDisplay) new SlotDisplay.ItemSlotDisplay(holder))
      .toList();
    return new SlotDisplay.Composite(displays);
  }

  default Ingredient toVanilla() {
    return new CustomIngredientImpl(this);
  }
}
