package slimeknights.tconstruct.tables.block.entity.inventory;

import cn.neoforged.neoforge.common.util.ValueIOSerializable;
import cn.neoforged.neoforge.transfer.IndexModifier;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.item.ItemResource;
import slimeknights.mantle.block.entity.MantleBlockEntity;

/** Interface for tinker chest TEs */
public interface IChestItemHandler extends ResourceHandler<ItemResource>, IndexModifier<ItemResource>, IScalingContainer, ValueIOSerializable {
  /** Sets the parent of this block */
  void setParent(MantleBlockEntity parent);
}
