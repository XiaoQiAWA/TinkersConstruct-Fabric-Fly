package cn.neoforged.neoforge.common.crafting;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * NeoForge 兼容层：承载自定义配料的原版 {@link Ingredient} 实现。
 *
 * <p>NeoForge 直接补丁 {@code Ingredient}，为其增加 {@code customIngredient} 字段并让
 * {@code test/items/isEmpty/acceptsItem/display/getSingleItem} 全部委托给自定义配料；
 * 这里用等价的子类实现：容器 {@link HolderSet} 固定为空的命名集合（永远不被读取），
 * 因此解码阶段不再物化候选物品，行为与 NeoForge 一致。</p>
 */
public final class CustomIngredientImpl extends Ingredient {
  /** 占位集合；自定义配料的所有行为都委托给 {@link #custom}，原版字段不会被读取。 */
  private static final HolderSet<Item> EMPTY_VALUES = HolderSet.emptyNamed(BuiltInRegistries.ITEM,
    TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("neoforge", "empty_custom_ingredient")));

  private final ICustomIngredient custom;

  public CustomIngredientImpl(ICustomIngredient custom) {
    super(EMPTY_VALUES);
    this.custom = custom;
  }

  /** 获取被包裹的自定义配料 */
  public ICustomIngredient custom() {
    return this.custom;
  }

  @Override
  public boolean test(ItemStack stack) {
    return this.custom.test(stack);
  }

  @Override
  public Stream<Holder<Item>> items() {
    return this.custom.items();
  }

  @Override
  public boolean isEmpty() {
    return this.custom.items().findAny().isEmpty();
  }

  @Override
  public boolean acceptsItem(Holder<Item> item) {
    return this.custom.items().anyMatch(item::equals);
  }

  @Override
  public SlotDisplay display() {
    return this.custom.display();
  }

  @Override
  public Optional<Holder<Item>> getSingleItem() {
    // 自定义配料不保证只有单个物品，按 NeoForge 的行为返回空
    return Optional.empty();
  }

  @Override
  public boolean equals(Object other) {
    return this == other || other instanceof CustomIngredientImpl ingredient && this.custom.equals(ingredient.custom);
  }

  @Override
  public int hashCode() {
    return this.custom.hashCode();
  }
}
