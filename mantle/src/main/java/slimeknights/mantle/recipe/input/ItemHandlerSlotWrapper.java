package slimeknights.mantle.recipe.input;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.item.ItemResource;
public record ItemHandlerSlotWrapper(ResourceHandler<ItemResource> parent, int index) implements SingleItemInput {
  @Override public ItemStack getItem() { return parent.getResource(index).toStack(parent.getAmountAsInt(index)); }
}
