package cn.neoforged.neoforge.client.extensions.common;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import cn.neoforged.bus.api.Event;

import java.util.function.Supplier;

/** NeoForge 兼容层：客户端扩展注册事件。 */
public class RegisterClientExtensionsEvent extends Event {
  public void registerItem(IClientItemExtensions extensions, Item... items) {
    for (Item item : items) {
      ClientExtensionsManager.registerItem(item, extensions);
    }
  }

  public void registerItem(IClientItemExtensions extensions, Supplier<? extends Item> item) {
    registerItem(extensions, item.get());
  }

  public void registerFluid(IClientFluidExtensions extensions, Fluid... fluids) {
    for (Fluid fluid : fluids) {
      ClientExtensionsManager.registerFluid(fluid, extensions);
    }
  }

  public void registerFluid(IClientFluidExtensions extensions, Supplier<? extends Fluid> fluid) {
    registerFluid(extensions, fluid.get());
  }

  public void registerBlock(IClientBlockExtensions extensions, net.minecraft.world.level.block.Block... blocks) {
    for (net.minecraft.world.level.block.Block block : blocks) {
      ClientExtensionsManager.registerBlock(block, extensions);
    }
  }

  public void registerBlock(IClientBlockExtensions extensions, Supplier<? extends net.minecraft.world.level.block.Block> block) {
    registerBlock(extensions, block.get());
  }
}
