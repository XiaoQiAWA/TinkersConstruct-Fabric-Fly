package cn.neoforged.neoforge.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/** NeoForge 兼容层：常用通用标签。 */
public final class Tags {
  private Tags() {
  }

  private static TagKey<Fluid> fluidTag(String path) {
    return TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath("c", path));
  }

  private static TagKey<Item> itemTag(String path) {
    return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
  }

  private static TagKey<Block> neoforgeBlockTag(String path) {
    return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("neoforge", path));
  }

  private static TagKey<Block> blockTag(String path) {
    return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", path));
  }

  public static final class Blocks {
    public static final TagKey<Block> NEEDS_WOOD_TOOL = neoforgeBlockTag("needs_wood_tool");
    public static final TagKey<Block> NEEDS_GOLD_TOOL = neoforgeBlockTag("needs_gold_tool");
    public static final TagKey<Block> NEEDS_NETHERITE_TOOL = neoforgeBlockTag("needs_netherite_tool");

    public static final TagKey<Block> FENCE_GATES_WOODEN = blockTag("fence_gates/wooden");
    public static final TagKey<Block> FENCES_WOODEN = blockTag("fences/wooden");
    public static final TagKey<Block> FENCES = blockTag("fences");
    public static final TagKey<Block> GLASS_BLOCKS_COLORLESS = blockTag("glass_blocks/colorless");
    public static final TagKey<Block> GLASS_BLOCKS_TINTED = blockTag("glass_blocks/tinted");
    public static final TagKey<Block> GLASS_BLOCKS = blockTag("glass_blocks");
    public static final TagKey<Block> GLASS_PANES_COLORLESS = blockTag("glass_panes/colorless");
    public static final TagKey<Block> GLASS_PANES = blockTag("glass_panes");
    public static final TagKey<Block> ORE_RATES_SINGULAR = blockTag("ore_rates/singular");
    public static final TagKey<Block> ORES_GOLD = blockTag("ores/gold");
    public static final TagKey<Block> ORES_IN_GROUND_NETHERRACK = blockTag("ores_in_ground/netherrack");
    public static final TagKey<Block> ORES = blockTag("ores");
    public static final TagKey<Block> STORAGE_BLOCKS_NETHERITE = blockTag("storage_blocks/netherite");
    public static final TagKey<Block> STORAGE_BLOCKS = blockTag("storage_blocks");

    private Blocks() {
    }
  }

  public static final class Fluids {
    public static final TagKey<Fluid> WATER = fluidTag("water");
    public static final TagKey<Fluid> LAVA = fluidTag("lava");
    public static final TagKey<Fluid> HONEY = fluidTag("honey");
    public static final TagKey<Fluid> POTION = fluidTag("potion");
    public static final TagKey<Fluid> BEETROOT_SOUP = fluidTag("beetroot_soup");
    public static final TagKey<Fluid> MUSHROOM_STEW = fluidTag("mushroom_stew");
    public static final TagKey<Fluid> RABBIT_STEW = fluidTag("rabbit_stew");
    public static final TagKey<Fluid> HIDDEN_FROM_RECIPE_VIEWERS = fluidTag("hidden_from_recipe_viewers");

    public static final TagKey<Fluid> MILK = fluidTag("milk");

    private Fluids() {
    }
  }

  public static final class Items {
    public static final TagKey<Item> POTIONS = itemTag("potions");
    public static final TagKey<Item> RODS_WOODEN = itemTag("rods/wooden");

    public static final TagKey<Item> ARMORS = itemTag("armors");
    public static final TagKey<Item> BONES = itemTag("bones");
    public static final TagKey<Item> CHESTS_WOODEN = itemTag("chests/wooden");
    public static final TagKey<Item> COBBLESTONES = itemTag("cobblestones");
    public static final TagKey<Item> CROPS_CARROT = itemTag("crops/carrot");
    public static final TagKey<Item> DUSTS_GLOWSTONE = itemTag("dusts/glowstone");
    public static final TagKey<Item> DUSTS_REDSTONE = itemTag("dusts/redstone");
    public static final TagKey<Item> DYES = itemTag("dyes");
    public static final TagKey<Item> END_STONES = itemTag("end_stones");
    public static final TagKey<Item> ENDER_PEARLS = itemTag("ender_pearls");
    public static final TagKey<Item> FEATHERS = itemTag("feathers");
    public static final TagKey<Item> FENCE_GATES_WOODEN = itemTag("fence_gates/wooden");
    public static final TagKey<Item> FENCES_WOODEN = itemTag("fences/wooden");
    public static final TagKey<Item> GEMS_AMETHYST = itemTag("gems/amethyst");
    public static final TagKey<Item> GEMS_DIAMOND = itemTag("gems/diamond");
    public static final TagKey<Item> GEMS_EMERALD = itemTag("gems/emerald");
    public static final TagKey<Item> GEMS_LAPIS = itemTag("gems/lapis");
    public static final TagKey<Item> GEMS_PRISMARINE = itemTag("gems/prismarine");
    public static final TagKey<Item> GEMS_QUARTZ = itemTag("gems/quartz");
    public static final TagKey<Item> GEMS = itemTag("gems");
    public static final TagKey<Item> GLASS_BLOCKS_COLORLESS = itemTag("glass_blocks/colorless");
    public static final TagKey<Item> GLASS_BLOCKS_TINTED = itemTag("glass_blocks/tinted");
    public static final TagKey<Item> GLASS_BLOCKS = itemTag("glass_blocks");
    public static final TagKey<Item> GLASS_PANES_COLORLESS = itemTag("glass_panes/colorless");
    public static final TagKey<Item> GLASS_PANES = itemTag("glass_panes");
    public static final TagKey<Item> GRAVELS = itemTag("gravels");
    public static final TagKey<Item> GUNPOWDERS = itemTag("gunpowders");
    public static final TagKey<Item> INGOTS_COPPER = itemTag("ingots/copper");
    public static final TagKey<Item> INGOTS_GOLD = itemTag("ingots/gold");
    public static final TagKey<Item> INGOTS_IRON = itemTag("ingots/iron");
    public static final TagKey<Item> INGOTS_NETHERITE = itemTag("ingots/netherite");
    public static final TagKey<Item> INGOTS = itemTag("ingots");
    public static final TagKey<Item> LEATHERS = itemTag("leathers");
    public static final TagKey<Item> MUSHROOMS = itemTag("mushrooms");
    public static final TagKey<Item> MUSIC_DISCS = itemTag("music_discs");
    public static final TagKey<Item> NUGGETS_GOLD = itemTag("nuggets/gold");
    public static final TagKey<Item> NUGGETS_IRON = itemTag("nuggets/iron");
    public static final TagKey<Item> NUGGETS = itemTag("nuggets");
    public static final TagKey<Item> OBSIDIANS = itemTag("obsidians");
    public static final TagKey<Item> ORE_RATES_DENSE = itemTag("ore_rates/dense");
    public static final TagKey<Item> ORE_RATES_SINGULAR = itemTag("ore_rates/singular");
    public static final TagKey<Item> ORE_RATES_SPARSE = itemTag("ore_rates/sparse");
    public static final TagKey<Item> ORES_DIAMOND = itemTag("ores/diamond");
    public static final TagKey<Item> ORES_EMERALD = itemTag("ores/emerald");
    public static final TagKey<Item> ORES_IN_GROUND_NETHERRACK = itemTag("ores_in_ground/netherrack");
    public static final TagKey<Item> ORES_NETHERITE_SCRAP = itemTag("ores/netherite_scrap");
    public static final TagKey<Item> ORES = itemTag("ores");
    public static final TagKey<Item> RAW_MATERIALS = itemTag("raw_materials");
    public static final TagKey<Item> RODS_BLAZE = itemTag("rods/blaze");
    public static final TagKey<Item> RODS = itemTag("rods");
    public static final TagKey<Item> SANDS_COLORLESS = itemTag("sands/colorless");
    public static final TagKey<Item> SANDS_RED = itemTag("sands/red");
    public static final TagKey<Item> SANDSTONE_BLOCKS = itemTag("sandstone/blocks");
    public static final TagKey<Item> SEEDS = itemTag("seeds");
    public static final TagKey<Item> SLIME_BALLS = itemTag("slime_balls");
    public static final TagKey<Item> STONES = itemTag("stones");
    public static final TagKey<Item> STORAGE_BLOCKS_COAL = itemTag("storage_blocks/coal");
    public static final TagKey<Item> STORAGE_BLOCKS_COPPER = itemTag("storage_blocks/copper");
    public static final TagKey<Item> STORAGE_BLOCKS_IRON = itemTag("storage_blocks/iron");
    public static final TagKey<Item> STORAGE_BLOCKS_LAPIS = itemTag("storage_blocks/lapis");
    public static final TagKey<Item> STORAGE_BLOCKS_REDSTONE = itemTag("storage_blocks/redstone");
    public static final TagKey<Item> STORAGE_BLOCKS = itemTag("storage_blocks");
    public static final TagKey<Item> STRINGS = itemTag("strings");
    public static final TagKey<Item> TOOLS_BOW = itemTag("tools/bow");
    public static final TagKey<Item> TOOLS_CROSSBOW = itemTag("tools/crossbow");
    public static final TagKey<Item> TOOLS_FISHING_ROD = itemTag("tools/fishing_rod");
    public static final TagKey<Item> TOOLS_SHEAR = itemTag("tools/shear");
    public static final TagKey<Item> TOOLS_SHIELD = itemTag("tools/shield");

    private Items() {
    }
  }
}
