package cn.neoforged.neoforge.fluids.crafting.display;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryFixedCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.neoforge.common.NeoForgeMod;

import java.util.stream.Stream;

/** 兼容层：单个液体的槽位显示。 */
public record FluidSlotDisplay(Holder<Fluid> fluid) implements SlotDisplay {
  public static final MapCodec<FluidSlotDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    RegistryFixedCodec.create(Registries.FLUID).fieldOf("fluid").forGetter(FluidSlotDisplay::fluid))
    .apply(instance, FluidSlotDisplay::new));
  public static final StreamCodec<RegistryFriendlyByteBuf, FluidSlotDisplay> STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.holderRegistry(Registries.FLUID), FluidSlotDisplay::fluid, FluidSlotDisplay::new);

  @Override
  public SlotDisplay.Type<FluidSlotDisplay> type() {
    return NeoForgeMod.FLUID_SLOT_DISPLAY.get();
  }

  @Override
  public <T> Stream<T> resolve(ContextMap context, DisplayContentsFactory<T> factory) {
    return factory instanceof ForFluidStacks<T> fluids ? Stream.of(fluids.forStack(fluid)) : Stream.empty();
  }
}
