package slimeknights.mantle.item;
import cn.neoforged.neoforge.fluids.FluidStack;
import cn.neoforged.neoforge.transfer.access.ItemAccess;
/** Native transactional constant-fluid handler for an item access. */
public class ConstantItemFluidHandler extends ConstantFluidContainerWrapper {
  public ConstantItemFluidHandler(FluidStack fluid, ItemAccess access) { super(fluid, access); }
}
