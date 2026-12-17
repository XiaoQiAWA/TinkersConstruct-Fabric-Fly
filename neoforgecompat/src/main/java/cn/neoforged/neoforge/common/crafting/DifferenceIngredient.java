/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import cn.neoforged.neoforge.common.NeoForgeMod;

/** Ingredient that matches everything from the first ingredient that is not included in the second ingredient */
public record DifferenceIngredient(Ingredient base, Ingredient subtracted) implements ICustomIngredient {
    public static final MapCodec<DifferenceIngredient> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder
                    .group(
                            Ingredient.CODEC.fieldOf("base").forGetter(DifferenceIngredient::base),
                            Ingredient.CODEC.fieldOf("subtracted").forGetter(DifferenceIngredient::subtracted))
                    .apply(builder, DifferenceIngredient::new));

    @Override
    public Stream<Holder<Item>> items() {
        // 数据包加载阶段物品的组件尚未绑定，构造 ItemStack 会抛 "Components not bound yet"。
        // 自定义配料在兼容层里会被物化成 Holder 集合，因此统一按 Holder 差集计算。
        var subtractedItems = subtracted.items().collect(java.util.stream.Collectors.toSet());
        return base.items().filter(holder -> !subtractedItems.contains(holder));
    }

    @Override
    public boolean test(ItemStack stack) {
        return base.test(stack) && !subtracted.test(stack);
    }

    @Override
    public boolean isSimple() {
        return base.items().findAny().isPresent() && subtracted.items().findAny().isPresent();
    }

    @Override
    public IngredientType<?> getType() {
        return NeoForgeMod.DIFFERENCE_INGREDIENT_TYPE.get();
    }

    /**
     * Gets the difference from the two ingredients
     * 
     * @param base       Ingredient the item must match
     * @param subtracted Ingredient the item must not match
     * @return Ingredient that {@code base} anything in base that is not in {@code subtracted}
     */
    public static Ingredient of(Ingredient base, Ingredient subtracted) {
        return new DifferenceIngredient(base, subtracted).toVanilla();
    }
}
