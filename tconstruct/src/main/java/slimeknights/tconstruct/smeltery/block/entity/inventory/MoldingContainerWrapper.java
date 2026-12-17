package slimeknights.tconstruct.smeltery.block.entity.inventory;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.item.ItemResource;
import cn.neoforged.neoforge.transfer.item.ItemUtil;
import slimeknights.tconstruct.library.recipe.molding.IMoldingContainer;

/** Wrapper around an item handler for the sake of use as a molding inventory */
@RequiredArgsConstructor
public class MoldingContainerWrapper implements IMoldingContainer {
  private final ResourceHandler<ItemResource> handler;
  private final int slot;

  @Getter @Setter
  private ItemStack pattern = ItemStack.EMPTY;

  @Override
  public ItemStack getMaterial() {
    return ItemUtil.getStack(handler, slot);
  }
}
