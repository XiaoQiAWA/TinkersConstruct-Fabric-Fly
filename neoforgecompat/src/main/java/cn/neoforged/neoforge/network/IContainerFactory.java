package cn.neoforged.neoforge.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** NeoForge 兼容层：带附加数据的容器工厂。 */
@FunctionalInterface
public interface IContainerFactory<T extends AbstractContainerMenu> {
  T create(int windowId, Inventory inventory, FriendlyByteBuf data);
}
