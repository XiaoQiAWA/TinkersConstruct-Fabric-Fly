package slimeknights.tconstruct.library.fluid;

import cn.neoforged.neoforge.transfer.DelegatingResourceHandler;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.TransferPreconditions;
import cn.neoforged.neoforge.transfer.fluid.FluidResource;
import cn.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Fluid handler view that permits insertion but rejects extraction. */
public class FillOnlyFluidHandler extends DelegatingResourceHandler<FluidResource> {
  public FillOnlyFluidHandler(ResourceHandler<FluidResource> parent) {
    super(parent);
  }

  @Override
  public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
    TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
    return 0;
  }

  @Override
  public int extract(FluidResource resource, int amount, TransactionContext transaction) {
    TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
    return 0;
  }
}
