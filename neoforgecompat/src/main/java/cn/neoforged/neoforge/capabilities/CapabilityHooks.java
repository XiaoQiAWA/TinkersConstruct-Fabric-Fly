package cn.neoforged.neoforge.capabilities;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import cn.neoforged.neoforge.common.NeoForgeMod;
import cn.neoforged.neoforge.fluids.CauldronFluidContent;
import cn.neoforged.neoforge.transfer.CombinedResourceHandler;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
import cn.neoforged.neoforge.transfer.item.BundleItemHandler;
import cn.neoforged.neoforge.transfer.item.ComposterWrapper;
import cn.neoforged.neoforge.transfer.item.ItemAccessItemHandler;
import cn.neoforged.neoforge.transfer.item.ItemResource;
import cn.neoforged.neoforge.transfer.item.LivingEntityEquipmentWrapper;
import cn.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import cn.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import cn.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

/**
 * 兼容层：原版方块/实体/物品的能力提供者（对应 NeoForge 的 CapabilityHooks）。
 *
 * <p>缺少这些默认提供者时，桶、炼药锅、原版容器以及玩家物品栏在能力查询下全部返回 null，
 * 匠魂的倒液、盛液、铸造与容器交互都会失效。</p>
 */
public final class CapabilityHooks {
  private CapabilityHooks() {
  }

  private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, ResourceHandler<ItemResource>> CHEST_COMBINER_HANDLER =
    new DoubleBlockCombiner.Combiner<>() {
      @Override
      public ResourceHandler<ItemResource> acceptDouble(ChestBlockEntity chest1, ChestBlockEntity chest2) {
        return new CombinedResourceHandler<>(VanillaContainerWrapper.of(chest1), VanillaContainerWrapper.of(chest2));
      }

      @Override
      public ResourceHandler<ItemResource> acceptSingle(ChestBlockEntity chest) {
        return VanillaContainerWrapper.of(chest);
      }

      @Override
      public ResourceHandler<ItemResource> acceptNone() {
        return null;
      }
    };

  /** 与原版容器、方块实体、物品对应的默认能力提供者（在模组注册之后调用）。 */
  public static void registerVanillaProviders(RegisterCapabilitiesEvent event) {
    // Blocks
    event.registerBlock(Capabilities.Item.BLOCK,
      (level, pos, state, blockEntity, side) -> ComposterWrapper.get(level, pos, side), Blocks.COMPOSTER);

    event.registerBlock(Capabilities.Item.BLOCK,
      (level, pos, state, blockEntity, side) -> ((ChestBlock) state.getBlock()).combine(state, level, pos, true)
        .apply(CHEST_COMBINER_HANDLER),
      Blocks.CHEST, Blocks.TRAPPED_CHEST);
    event.registerBlock(Capabilities.Item.BLOCK,
      (level, pos, state, blockEntity, side) -> ((ChestBlock) state.getBlock()).combine(state, level, pos, true)
        .apply(CHEST_COMBINER_HANDLER),
      Blocks.COPPER_CHEST.asList().toArray(Block[]::new));

    var sidedVanillaContainers = java.util.List.of(
      BlockEntityTypes.BLAST_FURNACE,
      BlockEntityTypes.BREWING_STAND,
      BlockEntityTypes.FURNACE,
      BlockEntityTypes.SMOKER,
      BlockEntityTypes.SHULKER_BOX);
    for (var type : sidedVanillaContainers) {
      event.registerBlockEntity(Capabilities.Item.BLOCK, type, WorldlyContainerWrapper::new);
    }

    var nonSidedVanillaContainers = java.util.List.of(
      BlockEntityTypes.BARREL,
      BlockEntityTypes.CHISELED_BOOKSHELF,
      BlockEntityTypes.DISPENSER,
      BlockEntityTypes.DROPPER,
      BlockEntityTypes.HOPPER,
      BlockEntityTypes.JUKEBOX,
      BlockEntityTypes.CRAFTER,
      BlockEntityTypes.DECORATED_POT,
      BlockEntityTypes.SHELF);
    for (var type : nonSidedVanillaContainers) {
      event.registerBlockEntity(Capabilities.Item.BLOCK, type, (container, side) -> VanillaContainerWrapper.of(container));
    }

    // Entities
    var containerEntities = java.util.List.of(
      EntityTypes.ACACIA_CHEST_BOAT,
      EntityTypes.BIRCH_CHEST_BOAT,
      EntityTypes.CHERRY_CHEST_BOAT,
      EntityTypes.DARK_OAK_CHEST_BOAT,
      EntityTypes.JUNGLE_CHEST_BOAT,
      EntityTypes.MANGROVE_CHEST_BOAT,
      EntityTypes.OAK_CHEST_BOAT,
      EntityTypes.SPRUCE_CHEST_BOAT,
      EntityTypes.BAMBOO_CHEST_RAFT,
      EntityTypes.PALE_OAK_CHEST_BOAT,
      EntityTypes.POPLAR_CHEST_BOAT,
      EntityTypes.CHEST_MINECART,
      EntityTypes.HOPPER_MINECART);
    for (var entityType : containerEntities) {
      event.registerEntity(Capabilities.Item.ENTITY, entityType, (entity, context) -> VanillaContainerWrapper.of(entity));
      event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, entityType, (entity, context) -> VanillaContainerWrapper.of(entity));
    }
    event.registerEntity(Capabilities.Item.ENTITY, EntityTypes.PLAYER,
      (player, context) -> PlayerInventoryWrapper.of(player.getInventory()));

    // Items
    event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new ItemAccessItemHandler(access, DataComponents.CONTAINER, 27),
      Items.SHULKER_BOX);
    event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new ItemAccessItemHandler(access, DataComponents.CONTAINER, 27),
      Items.DYED_SHULKER_BOX.asList().toArray(Item[]::new));

    event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new BundleItemHandler(access, DataComponents.BUNDLE_CONTENTS),
      Items.BUNDLE);
    event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new BundleItemHandler(access, DataComponents.BUNDLE_CONTENTS),
      Items.DYED_BUNDLE.asList().toArray(Item[]::new));
  }

  /** 兜底能力提供者：桶、牛奶桶、生物装备槽等（模组可覆盖）。 */
  public static void registerFallbackVanillaProviders(RegisterCapabilitiesEvent event) {
    // Entities
    for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
      event.registerEntity(Capabilities.Item.ENTITY, entityType, (entity, context) -> {
        if (entity instanceof AbstractHorse horse) {
          return VanillaContainerWrapper.of(horse.inventory);
        } else if (entity instanceof LivingEntity livingEntity) {
          var handsWrapper = LivingEntityEquipmentWrapper.of(livingEntity, EquipmentSlot.Type.HAND);
          var armorWrapper = LivingEntityEquipmentWrapper.of(livingEntity, EquipmentSlot.Type.HUMANOID_ARMOR);
          return new CombinedResourceHandler<>(handsWrapper, armorWrapper);
        }
        return null;
      });
    }

    // Items
    for (Item item : BuiltInRegistries.ITEM) {
      if (item.getClass() == BucketItem.class) {
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new BucketResourceHandler(access), item);
      }
    }

    // 牛奶桶在原版只是普通 Item，不继承 BucketItem，需要单独兜底且允许模组覆盖
    if (NeoForgeMod.MILK.isBound() && !Capabilities.Fluid.ITEM.hasProvider(Items.MILK_BUCKET)) {
      event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new BucketResourceHandler(access), Items.MILK_BUCKET);
    }
  }

  /** 炼药锅内容注册完成后登记其方块能力。 */
  public static void registerCauldronProviders(RegisterCapabilitiesEvent event) {
    CauldronFluidContent.registerCapabilities(event);
  }
}
