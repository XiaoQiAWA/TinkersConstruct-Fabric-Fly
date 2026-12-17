package slimeknights.tconstruct.library.utils;

import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.capabilities.Capabilities;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.access.ItemAccess;
import cn.neoforged.neoforge.transfer.fluid.FluidResource;
import cn.neoforged.neoforge.transfer.item.ItemResource;

import javax.annotation.Nullable;

/** Helpers for querying native item and fluid capabilities from stacks. */
public final class TinkerCapabilities {
  private TinkerCapabilities() {}

  @Nullable
  public static ResourceHandler<ItemResource> itemHandler(ItemStack stack) {
    if (stack.isEmpty()) {
      return null;
    }
    return stack.getCapability(Capabilities.Item.ITEM, ItemAccess.forStack(stack));
  }

  @Nullable
  public static ResourceHandler<FluidResource> fluidHandler(ItemStack stack) {
    if (stack.isEmpty()) {
      return null;
    }
    return stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
  }
}
