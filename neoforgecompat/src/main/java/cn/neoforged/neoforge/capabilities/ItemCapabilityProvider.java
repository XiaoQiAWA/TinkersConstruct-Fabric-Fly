package cn.neoforged.neoforge.capabilities;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** NeoForge 兼容层：物品能力提供者。 */
@FunctionalInterface
public interface ItemCapabilityProvider<T, C> {
  @Nullable
  T getCapability(ItemStack stack, C context);
}
