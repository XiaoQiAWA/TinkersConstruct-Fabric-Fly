/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import cn.neoforged.neoforge.common.NeoForgeMod;

/** Ingredient that matches if all child ingredients match */
public record IntersectionIngredient(List<Ingredient> children) implements ICustomIngredient {
    public IntersectionIngredient {
        if (children.isEmpty()) {
            throw new IllegalArgumentException("Intersection ingredient must have at least one child.");
        }
    }

    public static final MapCodec<IntersectionIngredient> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder
                    .group(
                            Ingredient.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("children").forGetter(IntersectionIngredient::children))
                    .apply(builder, IntersectionIngredient::new));

    /**
     * Gets an intersection ingredient
     * 
     * @param ingredients List of ingredients to match
     * @return Ingredient that only matches if all the passed ingredients match
     */
    public static Ingredient of(Ingredient... ingredients) {
        if (ingredients.length == 1)
            return ingredients[0];

        return new IntersectionIngredient(Arrays.asList(ingredients)).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        for (var child : children) {
            if (!child.test(stack)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Stream<Holder<Item>> items() {
        // 数据包加载阶段物品的组件尚未绑定，构造 ItemStack 会抛 "Components not bound yet"，
        // 统一按 Holder 集合交集计算。
        var itemSets = children.stream().map(child -> child.items().collect(java.util.stream.Collectors.toSet())).toList();
        if (itemSets.isEmpty()) {
            return Stream.empty();
        }
        return itemSets.getFirst().stream()
                .filter(holder -> itemSets.stream().allMatch(set -> set.contains(holder)));
    }

    @Override
    public boolean isSimple() {
        for (var child : children) {
            if (!child.items().findAny().isPresent()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public IngredientType<?> getType() {
        return NeoForgeMod.INTERSECTION_INGREDIENT_TYPE.get();
    }
}
