package cn.neoforged.neoforge.client.extensions.common;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

import java.util.IdentityHashMap;
import java.util.Map;

/** NeoForge 兼容层：客户端扩展存储。 */
public final class ClientExtensionsManager {
  private static final Map<Fluid, IClientFluidExtensions> FLUID_EXTENSIONS = new IdentityHashMap<>();
  public static final Map<net.minecraft.world.level.block.Block, IClientBlockExtensions> BLOCK_EXTENSIONS = new IdentityHashMap<>();
  public static final Map<net.minecraft.world.effect.MobEffect, IClientMobEffectExtensions> MOB_EFFECT_EXTENSIONS = new IdentityHashMap<>();
  private static final Map<Item, IClientItemExtensions> ITEM_EXTENSIONS = new IdentityHashMap<>();

  private ClientExtensionsManager() {
  }

  public static void registerItem(Item item, IClientItemExtensions extensions) {
    ITEM_EXTENSIONS.put(item, extensions);
  }

  public static IClientItemExtensions item(Item item) {
    return ITEM_EXTENSIONS.getOrDefault(item, IClientItemExtensions.DEFAULT);
  }

  public static void registerBlock(net.minecraft.world.level.block.Block block, IClientBlockExtensions extensions) {
    BLOCK_EXTENSIONS.put(block, extensions);
  }

  public static void registerMobEffect(net.minecraft.world.effect.MobEffect effect, IClientMobEffectExtensions extensions) {
    MOB_EFFECT_EXTENSIONS.put(effect, extensions);
  }

  public static void registerFluid(Fluid fluid, IClientFluidExtensions extensions) {
    FLUID_EXTENSIONS.put(fluid, extensions);
  }

  public static IClientFluidExtensions fluid(Fluid fluid) {
    return FLUID_EXTENSIONS.getOrDefault(fluid, IClientFluidExtensions.DEFAULT);
  }

  /** 物品扩展：按物品查询。 */
  public static IClientItemExtensions itemExtension(Item item) {
    return item(item);
  }
}
