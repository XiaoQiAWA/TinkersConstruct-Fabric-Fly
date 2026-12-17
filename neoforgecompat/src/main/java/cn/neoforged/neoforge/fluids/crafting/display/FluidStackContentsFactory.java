package cn.neoforged.neoforge.fluids.crafting.display;

import cn.neoforged.neoforge.fluids.FluidStack;

/**
 * 兼容层：直接返回液体堆叠的显示内容工厂。
 *
 * <p>对应原版 {@code SlotDisplay.ItemStackContentsFactory} 的液体版本。</p>
 */
public class FluidStackContentsFactory implements ForFluidStacks<FluidStack> {
  public static final FluidStackContentsFactory INSTANCE = new FluidStackContentsFactory();

  @Override
  public FluidStack forStack(FluidStack fluid) {
    return fluid;
  }
}
