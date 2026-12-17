package cn.neoforged.neoforge.fluids.crafting.display;

import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.neoforge.fluids.FluidInstance;
import cn.neoforged.neoforge.fluids.FluidStack;

/**
 * 兼容层：液体版的 {@link DisplayContentsFactory}。
 *
 * <p>对应 NeoForge 的 {@code ForFluidStacks}，把液体或液体堆叠转换成显示数据。</p>
 */
public interface ForFluidStacks<T> extends DisplayContentsFactory<T> {
  /** 为液体 Holder 提供显示数据。 */
  default T forStack(Holder<Fluid> fluid) {
    return forStack(new FluidStack(fluid, FluidInstance.BUCKET_VOLUME));
  }

  /** 为液体提供显示数据。 */
  default T forStack(Fluid fluid) {
    return forStack(fluid.builtInRegistryHolder());
  }

  /** 为液体堆叠提供显示数据。 */
  T forStack(FluidStack fluid);
}
