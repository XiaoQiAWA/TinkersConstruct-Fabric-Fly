package cn.neoforged.neoforge.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.access.ItemAccess;
import cn.neoforged.neoforge.transfer.fluid.FluidResource;
import cn.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/** NeoForge 兼容层：常用能力常量。 */
public final class Capabilities {
  private Capabilities() {
  }

  public static final class Fluid {
    public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM =
      new ItemCapability<>("fluid/item");
    public static final BlockCapability<ResourceHandler<FluidResource>, @Nullable Direction> BLOCK =
      new BlockCapability<>("fluid/block");
    public static final EntityCapability<ResourceHandler<FluidResource>, @Nullable Direction> ENTITY =
      EntityCapability.create("fluid_handler");

    private Fluid() {
    }
  }

  public static final class Item {
    public static final BlockCapability<ResourceHandler<ItemResource>, @Nullable Direction> BLOCK =
      new BlockCapability<>("item/block");
    public static final ItemCapability<ResourceHandler<ItemResource>, ItemAccess> ITEM =
      new ItemCapability<>("item/item");
    public static final EntityCapability<ResourceHandler<ItemResource>, @Nullable Void> ENTITY =
      EntityCapability.createVoid("item_handler", ResourceHandler.class);
    public static final EntityCapability<ResourceHandler<ItemResource>, @Nullable Direction> ENTITY_AUTOMATION =
      EntityCapability.create("item_handler_automation");

    private Item() {
    }
  }

  public static final class Energy {
    public static final BlockCapability<cn.neoforged.neoforge.transfer.energy.EnergyHandler, @Nullable Direction> BLOCK =
      new BlockCapability<>("energy/block");
    public static final ItemCapability<cn.neoforged.neoforge.transfer.energy.EnergyHandler, ItemAccess> ITEM =
      new ItemCapability<>("energy/item");

    private Energy() {
    }
  }

  /** 便捷方法：从方块实体读取物品能力。 */
  @Nullable
  public static ResourceHandler<ItemResource> getItemHandler(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                                                             @Nullable BlockEntity blockEntity, @Nullable Direction side) {
    return Item.BLOCK.getCapability(level, pos, null, blockEntity, side);
  }
}
