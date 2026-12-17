package cn.neoforged.neoforge.fluids;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import cn.neoforged.neoforge.common.MutableDataComponentHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/** NeoForge 兼容层：流体栈。 */
public final class FluidStack implements MutableDataComponentHolder, FluidInstance {
  public static final MapCodec<FluidStack> MAP_CODEC = MapCodec.recursive(
    "FluidStack",
    codec -> RecordCodecBuilder.mapCodec(instance -> instance.group(
        FLUID_HOLDER_CODEC.fieldOf(FIELD_ID).forGetter(FluidStack::typeHolder),
        ExtraCodecs.POSITIVE_INT.fieldOf(FIELD_AMOUNT).forGetter(FluidStack::getAmount),
        DataComponentPatch.CODEC.optionalFieldOf(FIELD_COMPONENTS, DataComponentPatch.EMPTY)
          .forGetter(stack -> stack.components.asPatch()))
      .apply(instance, FluidStack::new)));

  public static final Codec<FluidStack> CODEC = Codec.lazyInitialized(MAP_CODEC::codec);

  public static Codec<FluidStack> fixedAmountCodec(int amount) {
    return Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(
        FLUID_HOLDER_CODEC.fieldOf(FIELD_ID).forGetter(FluidStack::typeHolder),
        DataComponentPatch.CODEC.optionalFieldOf(FIELD_COMPONENTS, DataComponentPatch.EMPTY)
          .forGetter(stack -> stack.components.asPatch()))
      .apply(instance, (holder, patch) -> new FluidStack(holder, amount, patch))));
  }

  public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
    .xmap(optional -> optional.orElse(FluidStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));

  public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<>() {
    @Override
    public FluidStack decode(RegistryFriendlyByteBuf buffer) {
      int amount = buffer.readVarInt();
      if (amount <= 0) {
        return FluidStack.EMPTY;
      }
      Holder<Fluid> holder = FLUID_HOLDER_STREAM_CODEC.decode(buffer);
      DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(buffer);
      return new FluidStack(holder, amount, patch);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, FluidStack stack) {
      if (stack.isEmpty()) {
        buffer.writeVarInt(0);
      } else {
        buffer.writeVarInt(stack.getAmount());
        FLUID_HOLDER_STREAM_CODEC.encode(buffer, stack.typeHolder());
        DataComponentPatch.STREAM_CODEC.encode(buffer, stack.components.asPatch());
      }
    }
  };

  public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = new StreamCodec<>() {
    @Override
    public FluidStack decode(RegistryFriendlyByteBuf buffer) {
      FluidStack stack = OPTIONAL_STREAM_CODEC.decode(buffer);
      if (stack.isEmpty()) {
        throw new DecoderException("Empty FluidStack not allowed");
      }
      return stack;
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, FluidStack stack) {
      if (stack.isEmpty()) {
        throw new EncoderException("Empty FluidStack not allowed");
      }
      OPTIONAL_STREAM_CODEC.encode(buffer, stack);
    }
  };

  public static final FluidStack EMPTY = new FluidStack((Void) null);

  private int amount;
  private final @Nullable Holder<Fluid> fluid;
  private final PatchedDataComponentMap components;

  public FluidStack(Fluid fluid, int amount, DataComponentPatch patch) {
    this(fluid.builtInRegistryHolder(), amount, patch);
  }

  public FluidStack(Fluid fluid, int amount) {
    this(fluid, amount, DataComponentPatch.EMPTY);
  }

  public FluidStack(Holder<Fluid> fluid, int amount) {
    this(fluid, amount, DataComponentPatch.EMPTY);
  }

  public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch patch) {
    this(fluid, amount, PatchedDataComponentMap.fromPatch(fluid.components(), patch));
  }

  private FluidStack(Holder<Fluid> fluid, int amount, PatchedDataComponentMap components) {
    this.fluid = fluid;
    this.amount = amount;
    this.components = components;
  }

  private FluidStack(@Nullable Void unused) {
    this.fluid = null;
    this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
  }

  @Override
  public <T> T get(DataComponentType<? extends T> type) {
    return components.get(type);
  }

  @Override
  public DataComponentMap getComponents() {
    return isEmpty() ? DataComponentMap.EMPTY : components;
  }

  public DataComponentMap getPrototype() {
    return isEmpty() ? DataComponentMap.EMPTY : typeHolder().components();
  }

  public DataComponentPatch getComponentsPatch() {
    return !this.isEmpty() ? this.components.asPatch() : DataComponentPatch.EMPTY;
  }

  public DataComponentMap immutableComponents() {
    return !this.isEmpty() ? this.components.toImmutableMap() : DataComponentMap.EMPTY;
  }

  public boolean hasNonDefault(DataComponentType<?> type) {
    return !isEmpty() && components.hasNonDefault(type);
  }

  public boolean isComponentsPatchEmpty() {
    return !this.isEmpty() ? this.components.asPatch().isEmpty() : true;
  }

  public boolean isEmpty() {
    return this == EMPTY || fluid.value() == Fluids.EMPTY || this.amount <= 0;
  }

  public FluidStack split(int amount) {
    int split = Math.min(amount, getAmount());
    FluidStack stack = this.copyWithAmount(split);
    this.shrink(split);
    return stack;
  }

  public FluidStack copyAndClear() {
    if (this.isEmpty()) {
      return EMPTY;
    }
    FluidStack stack = this.copy();
    this.setAmount(0);
    return stack;
  }

  public Fluid getFluid() {
    return typeHolder().value();
  }

  @Override
  public Holder<Fluid> typeHolder() {
    return isEmpty() ? Fluids.EMPTY.builtInRegistryHolder() : fluid;
  }

  public boolean is(Predicate<Holder<Fluid>> holderPredicate) {
    return holderPredicate.test(this.typeHolder());
  }

  public FluidStack copy() {
    if (this.isEmpty()) {
      return EMPTY;
    }
    return new FluidStack(typeHolder(), amount(), this.components.copy());
  }

  public FluidStack copyWithAmount(int amount) {
    if (this.isEmpty()) {
      return EMPTY;
    }
    FluidStack stack = this.copy();
    stack.setAmount(amount);
    return stack;
  }

  public FluidStack transmuteCopy(Fluid newFluid) {
    return transmuteCopy(newFluid, amount());
  }

  public FluidStack transmuteCopy(Fluid newFluid, int newAmount) {
    return isEmpty() ? EMPTY : new FluidStack(newFluid, newAmount, components.asPatch());
  }

  public static boolean matches(FluidStack first, FluidStack second) {
    if (first == second) {
      return true;
    }
    return first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
  }

  public static boolean matches(FluidStack a, @Nullable FluidStackTemplate b) {
    if (b == null) {
      return a.isEmpty();
    }
    return a.amount() == b.amount() && isSameFluidSameComponents(a, b);
  }

  public static boolean isSameFluid(FluidStack first, FluidStack second) {
    return first.is(second.getFluid());
  }

  public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
    if (!first.is(second.getFluid())) {
      return false;
    }
    return first.isEmpty() && second.isEmpty() || Objects.equals(first.components, second.components);
  }

  public static boolean isSameFluid(FluidStack a, @Nullable FluidStackTemplate b) {
    return b == null ? a.isEmpty() : a.is(b.fluid());
  }

  public static boolean isSameFluidSameComponents(FluidStack a, @Nullable FluidStackTemplate b) {
    if (a.isEmpty() || b == null) {
      return a.isEmpty() == (b == null);
    }
    return a.is(b.fluid()) && a.components.asPatch().equals(b.components());
  }

  public static MapCodec<FluidStack> lenientOptionalFieldOf(String fieldName) {
    return CODEC.lenientOptionalFieldOf(fieldName)
      .xmap(optional -> optional.orElse(EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
  }

  public static int hashFluidAndComponents(@Nullable FluidStack stack) {
    if (stack != null) {
      int result = 31 + stack.getFluid().hashCode();
      return 31 * result + stack.getComponents().hashCode();
    }
    return 0;
  }

  public String getDescriptionId() {
    return Util.makeDescriptionId("fluid", BuiltInRegistries.FLUID.getKey(this.getFluid()));
  }

  @Override
  public String toString() {
    return this.getAmount() + " " + this.getFluid();
  }

  public List<Component> getTooltipLines(Item.TooltipContext context, @Nullable Player player, TooltipFlag flag) {
    TooltipDisplay tooltipDisplay = this.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
    if (!flag.isCreative() && tooltipDisplay.hideTooltip()) {
      return List.of();
    }
    List<Component> lines = Lists.newArrayList();
    lines.add(this.getHoverName());
    if (flag.isAdvanced()) {
      lines.add(Component.literal(BuiltInRegistries.FLUID.getKey(getFluid()).toString()).withStyle(ChatFormatting.DARK_GRAY));
      int componentCount = this.components.size();
      if (componentCount > 0) {
        lines.add(Component.translatable("item.components", componentCount).withStyle(ChatFormatting.DARK_GRAY));
      }
    }
    return lines;
  }

  @Nullable
  @Override
  public <T> T set(DataComponentType<T> type, @Nullable T component) {
    return this.components.set(type, component);
  }

  public <T> @Nullable T set(TypedDataComponent<T> value) {
    return components.set(value);
  }

  @Nullable
  @Override
  public <T> T remove(DataComponentType<? extends T> type) {
    return this.components.remove(type);
  }

  @Override
  public void applyComponents(DataComponentPatch patch) {
    this.components.applyPatch(patch);
  }

  @Override
  public void applyComponents(DataComponentMap components) {
    this.components.setAll(components);
  }

  public Component getHoverName() {
    return Component.translatable(getDescriptionId());
  }

  @Override
  public int amount() {
    return this.isEmpty() ? 0 : this.amount;
  }

  public int getAmount() {
    return amount();
  }

  public void setAmount(int amount) {
    this.amount = amount;
  }

  public void limitSize(int amount) {
    if (!this.isEmpty() && this.getAmount() > amount) {
      this.setAmount(amount);
    }
  }

  public void grow(int addedAmount) {
    this.setAmount(this.getAmount() + addedAmount);
  }

  public void shrink(int removedAmount) {
    this.grow(-removedAmount);
  }
}
