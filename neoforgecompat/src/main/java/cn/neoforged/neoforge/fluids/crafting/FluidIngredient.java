package cn.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** NeoForge 兼容层：流体配料。 */
public abstract class FluidIngredient implements Predicate<FluidStack> {
  public static final Codec<FluidIngredient> CODEC = FluidIngredientCodecs.codec();
  public static final StreamCodec<RegistryFriendlyByteBuf, FluidIngredient> STREAM_CODEC = FluidIngredientCodecs.streamCodec();
  public static final StreamCodec<RegistryFriendlyByteBuf, Optional<FluidIngredient>> OPTIONAL_STREAM_CODEC =
    ByteBufCodecs.optional(STREAM_CODEC);

  @Nullable
  private List<Holder<Fluid>> fluids;

  public final List<Holder<Fluid>> fluids() {
    if (fluids == null) {
      fluids = generateFluids().toList();
    }
    return fluids;
  }

  @Override
  public abstract boolean test(FluidStack fluidStack);

  protected abstract Stream<Holder<Fluid>> generateFluids();

  public SlotDisplay display() {
    return new SlotDisplay.Composite(fluids().stream().map(FluidIngredient::displayForSingleFluid).toList());
  }

  public abstract boolean isSimple();

  public abstract FluidIngredientType<?> getType();

  @Override
  public abstract int hashCode();

  @Override
  public abstract boolean equals(@Nullable Object obj);

  public static SlotDisplay displayForSingleFluid(Holder<Fluid> holder) {
    return new cn.neoforged.neoforge.fluids.crafting.display.FluidSlotDisplay(holder);
  }

  public static FluidIngredient of(FluidStack... fluids) {
    return of(Arrays.stream(fluids).map(FluidStack::getFluid));
  }

  public static FluidIngredient of(Fluid... fluids) {
    return of(Arrays.stream(fluids));
  }

  public static FluidIngredient of(Stream<Fluid> fluids) {
    return of(HolderSet.direct(fluids.map(Fluid::builtInRegistryHolder).toList()));
  }

  public static FluidIngredient of(HolderSet<Fluid> fluids) {
    return new SimpleFluidIngredient(fluids);
  }
}
