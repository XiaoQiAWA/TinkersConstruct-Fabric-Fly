package cn.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.HolderSetCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import cn.neoforged.neoforge.fluids.FluidInstance;
import cn.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

/** NeoForge 兼容层：由流体集合定义的简单流体配料。 */
public class SimpleFluidIngredient extends FluidIngredient {
  private static final Codec<HolderSet<Fluid>> HOLDER_SET_NO_EMPTY_FLUID =
    HolderSetCodec.create(Registries.FLUID, FluidInstance.FLUID_HOLDER_CODEC, false);

  static final Codec<SimpleFluidIngredient> CODEC = ExtraCodecs.nonEmptyHolderSet(HOLDER_SET_NO_EMPTY_FLUID)
    .xmap(SimpleFluidIngredient::new, SimpleFluidIngredient::fluidSet);

  static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidIngredient> CONTENTS_STREAM_CODEC =
    ByteBufCodecs.holderSet(Registries.FLUID).map(SimpleFluidIngredient::new, SimpleFluidIngredient::fluidSet);

  private final HolderSet<Fluid> values;

  public SimpleFluidIngredient(HolderSet<Fluid> values) {
    this.values = values;
  }

  @Override
  public boolean test(FluidStack fluidStack) {
    return values.contains(fluidStack.typeHolder());
  }

  @Override
  protected Stream<Holder<Fluid>> generateFluids() {
    return values.stream();
  }

  @Override
  public boolean isSimple() {
    return true;
  }

  @Override
  public FluidIngredientType<?> getType() {
    return FluidIngredientCodecs.simpleType();
  }

  @Override
  public SlotDisplay display() {
    // 兼容层未单独注册标签槽位显示类型，这里统一展开为逐个液体的槽位显示组合
    return super.display();
  }

  @Override
  public int hashCode() {
    return fluidSet().hashCode();
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (this == obj) {
      return true;
    }
    return obj instanceof SimpleFluidIngredient other && other.fluidSet().equals(this.fluidSet());
  }

  public HolderSet<Fluid> fluidSet() {
    return values;
  }
}
