package slimeknights.mantle.plugin.jei.fluid;

import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.fabric.ingredients.fluids.JeiFluidIngredient;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** Helpers for converting between Mantle's {@link FluidStack} and Fabric JEI's {@link IJeiFluidIngredient}. */
public final class JeiFluidHelper {
  private JeiFluidHelper() {}

  /**
   * 显示用的液体形态：流动形态统一换成静止形态。
   *
   * <p>配方标签（例如 {@code c:water}）会同时匹配 {@code minecraft:water} 与
   * {@code minecraft:flowing_water}。原版只为静止形态烘焙了液体模型，流动形态查询会落到
   * 缺失模型上，JEI 里就会显示成黑紫缺失贴图。显示时统一使用静止形态即可。</p>
   */
  private static Fluid displayFluid(Fluid fluid) {
    if (fluid instanceof FlowingFluid flowing) {
      Fluid source = flowing.getSource().getType();
      if (source != flowing) {
        return source;
      }
    }
    return fluid;
  }

  /** Fabric JEI 的液体单位是 droplets（1 桶 = 81000 droplets），台面堆叠使用 mB（1 桶 = 1000 mB）。 */
  private static final long DROPLETS_PER_MB = 81L;

  private static long toDroplets(long millibuckets) {
    return millibuckets > Long.MAX_VALUE / DROPLETS_PER_MB ? Long.MAX_VALUE : millibuckets * DROPLETS_PER_MB;
  }

  /** Converts a fluid stack into a JEI fluid ingredient */
  public static IJeiFluidIngredient of(FluidStack stack) {
    return new JeiFluidIngredient(FluidVariant.of(displayFluid(stack.getFluid()), stack.getComponentsPatch()), toDroplets(stack.getAmount()));
  }

  /** Converts a fluid into a JEI fluid ingredient */
  public static IJeiFluidIngredient of(Fluid fluid, long amount) {
    return new JeiFluidIngredient(FluidVariant.of(displayFluid(fluid)), toDroplets(amount));
  }

  /** Converts a list of fluid stacks into JEI fluid ingredients */
  public static List<IJeiFluidIngredient> of(List<FluidStack> stacks) {
    return stacks.stream().map(JeiFluidHelper::of).toList();
  }

  /** Converts a JEI fluid ingredient into a fluid stack */
  public static FluidStack toStack(IJeiFluidIngredient ingredient) {
    FluidVariant variant = ingredient.getFluidVariant();
    return new FluidStack(variant.getFluid(), (int)Math.min(Integer.MAX_VALUE, ingredient.getAmount() / DROPLETS_PER_MB), variant.getComponentsPatch());
  }

  /** Gets the fluid displayed in a JEI slot, or {@link FluidStack#EMPTY} if the slot has no fluid */
  public static FluidStack getDisplayed(IRecipeSlotView slot) {
    return slot.getDisplayedIngredient(FabricTypes.FLUID_STACK).map(JeiFluidHelper::toStack).orElse(FluidStack.EMPTY);
  }
}
