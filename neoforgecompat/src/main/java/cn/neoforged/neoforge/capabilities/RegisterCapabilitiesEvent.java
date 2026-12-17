package cn.neoforged.neoforge.capabilities;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：能力注册事件。 */
public class RegisterCapabilitiesEvent extends Event {
  public <T, C> void registerItem(ItemCapability<T, C> capability, ItemCapabilityProvider<T, C> provider, Item... items) {
    for (Item item : items) {
      capability.register(item, provider);
    }
  }

  public <T, C> void registerBlock(BlockCapability<T, C> capability, BlockCapabilityProvider<T, C> provider, Block... blocks) {
    for (Block block : blocks) {
      capability.register(block, provider);
    }
  }

  /** 按方块实体类型注册能力。 */
  public <T, C, E extends net.minecraft.world.level.block.entity.BlockEntity> void registerBlockEntity(
      BlockCapability<T, C> capability, net.minecraft.world.level.block.entity.BlockEntityType<? extends E> type,
      BlockEntityCapabilityProvider<E, T, C> provider) {
    capability.registerBlockEntity(type, provider);
  }

  public <T, C, E extends net.minecraft.world.entity.Entity> void registerEntity(
      EntityCapability<T, C> capability, net.minecraft.world.entity.EntityType<E> type,
      ICapabilityProvider<? super E, C, T> provider) {
    capability.register(type, provider);
  }
}
