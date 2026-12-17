package slimeknights.tconstruct.fluids.util;

import cn.neoforged.neoforge.fluids.FluidStack;
import cn.neoforged.neoforge.transfer.access.ItemAccess;
import cn.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

/** @deprecated use the shared native container handler. */
@Deprecated(forRemoval = true)
public class ConstantFluidContainerWrapper extends slimeknights.mantle.item.ConstantFluidHandlerItem {
  public ConstantFluidContainerWrapper(FluidStack fluid, ItemAccess access) { super(fluid, access); }
  public ConstantFluidContainerWrapper(FluidStack fluid, ItemAccess access, @Nullable ItemResource empty) { super(fluid, access, empty); }
}
