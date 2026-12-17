package cn.neoforged.neoforge.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * NeoForge 兼容层：带数量的配料。
 *
 * <p>{@link Ingredient} 本身不包含数量信息，此类用于包裹数量并提供标准序列化格式。</p>
 */
public final class SizedIngredient {
  /** 嵌套编解码器，数量与配料分开序列化。 */
  public static final Codec<SizedIngredient> NESTED_CODEC = RecordCodecBuilder.create(instance -> instance.group(
      Ingredient.CODEC.fieldOf("ingredient").forGetter(SizedIngredient::ingredient),
      ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(SizedIngredient::count)
  ).apply(instance, SizedIngredient::new));

  public static final StreamCodec<RegistryFriendlyByteBuf, SizedIngredient> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC, SizedIngredient::ingredient,
      ByteBufCodecs.VAR_INT, SizedIngredient::count,
      SizedIngredient::new);

  public static SizedIngredient of(ItemLike item, int count) {
    return new SizedIngredient(Ingredient.of(item), count);
  }

  private final Ingredient ingredient;
  private final int count;

  public SizedIngredient(Ingredient ingredient, int count) {
    if (count <= 0) {
      throw new IllegalArgumentException("Size must be positive");
    }
    this.ingredient = ingredient;
    this.count = count;
  }

  public Ingredient ingredient() {
    return ingredient;
  }

  public int count() {
    return count;
  }

  /** 同时校验物品与数量。 */
  public boolean test(ItemStack stack) {
    return ingredient.test(stack) && stack.getCount() >= count;
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof SizedIngredient other)) {
      return false;
    }
    return count == other.count && ingredient.equals(other.ingredient);
  }

  @Override
  public int hashCode() {
    return Objects.hash(ingredient, count);
  }

  @Override
  public String toString() {
    return count + "x " + ingredient;
  }
}
