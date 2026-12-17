package cn.neoforged.neoforge.fluids.crafting.display;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import cn.neoforged.neoforge.common.NeoForgeMod;
import cn.neoforged.neoforge.fluids.FluidStackTemplate;

import java.util.stream.Stream;

/** 兼容层：带数量与数据组件的液体堆叠槽位显示。 */
public record FluidStackSlotDisplay(FluidStackTemplate stack) implements SlotDisplay {
  public static final MapCodec<FluidStackSlotDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    FluidStackTemplate.CODEC.fieldOf("fluid").forGetter(FluidStackSlotDisplay::stack))
    .apply(instance, FluidStackSlotDisplay::new));
  public static final StreamCodec<RegistryFriendlyByteBuf, FluidStackSlotDisplay> STREAM_CODEC = StreamCodec.composite(
    FluidStackTemplate.STREAM_CODEC, FluidStackSlotDisplay::stack, FluidStackSlotDisplay::new);

  @Override
  public SlotDisplay.Type<FluidStackSlotDisplay> type() {
    return NeoForgeMod.FLUID_STACK_SLOT_DISPLAY.get();
  }

  @Override
  public <T> Stream<T> resolve(ContextMap context, DisplayContentsFactory<T> factory) {
    return factory instanceof ForFluidStacks<T> stacks ? Stream.of(stacks.forStack(stack.create())) : Stream.empty();
  }
}
