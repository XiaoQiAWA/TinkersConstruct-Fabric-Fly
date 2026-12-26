package cn.neoforged.neoforge.common;

import com.google.common.collect.Sets;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** NeoForge 兼容层：常用物品能力常量（与 NeoForge 上游保持一致）。 */
public final class ItemAbilities {
  /** 用于查询物品是否像对应工具一样参与破坏方块 */
  public static final ItemAbility AXE_DIG = ItemAbility.get("axe_dig");
  public static final ItemAbility PICKAXE_DIG = ItemAbility.get("pickaxe_dig");
  public static final ItemAbility SHOVEL_DIG = ItemAbility.get("shovel_dig");
  public static final ItemAbility HOE_DIG = ItemAbility.get("hoe_dig");
  public static final ItemAbility SWORD_DIG = ItemAbility.get("sword_dig");
  public static final ItemAbility SHEARS_DIG = ItemAbility.get("shears_dig");

  /** 铲子熄灭营火 */
  public static final ItemAbility SHOVEL_DOUSE = ItemAbility.get("shovel_douse");

  /** 剑的横扫攻击判定 */
  public static final ItemAbility SWORD_SWEEP = ItemAbility.get("sword_sweep");

  /** 剪刀类右键采集（如蜜脾） */
  public static final ItemAbility SHEARS_HARVEST = ItemAbility.get("shears_harvest");
  /** 剪刀类移除狼铠 */
  public static final ItemAbility SHEARS_REMOVE_ARMOR = ItemAbility.get("shears_remove_armor");
  /** 剪刀类雕刻（如南瓜） */
  public static final ItemAbility SHEARS_CARVE = ItemAbility.get("shears_carve");
  /** 剪刀类解除机关（如绊线） */
  public static final ItemAbility SHEARS_DISARM = ItemAbility.get("shears_disarm");
  /** 剪刀类修剪（如阻止藤蔓生长） */
  public static final ItemAbility SHEARS_TRIM = ItemAbility.get("shears_trim");

  /** 斧头剥皮、刮漆、去蜡 */
  public static final ItemAbility AXE_STRIP = ItemAbility.get("axe_strip");
  public static final ItemAbility AXE_SCRAPE = ItemAbility.get("axe_scrape");
  public static final ItemAbility AXE_WAX_OFF = ItemAbility.get("axe_wax_off");
  /** 铲子铺路 */
  public static final ItemAbility SHOVEL_FLATTEN = ItemAbility.get("shovel_flatten");
  /** 锄头耕地 */
  public static final ItemAbility HOE_TILL = ItemAbility.get("hoe_till");

  public static final ItemAbility FISHING_ROD_CAST = ItemAbility.get("fishing_rod_cast");
  public static final ItemAbility TRIDENT_THROW = ItemAbility.get("trident_throw");
  public static final ItemAbility BRUSH_BRUSH = ItemAbility.get("brush_brush");
  public static final ItemAbility FIRESTARTER_LIGHT = ItemAbility.get("firestarter_light");
  public static final ItemAbility SPYGLASS_SCOPE = ItemAbility.get("spyglass_scope");

  /** 各类原版工具的默认能力集合 */
  public static final Set<ItemAbility> DEFAULT_SHEARS_ACTIONS = of(
    SHEARS_DIG, SHEARS_HARVEST, SHEARS_REMOVE_ARMOR, SHEARS_CARVE, SHEARS_DISARM, SHEARS_TRIM);
  public static final Set<ItemAbility> DEFAULT_FISHING_ROD_ACTIONS = of(FISHING_ROD_CAST);
  public static final Set<ItemAbility> DEFAULT_TRIDENT_ACTIONS = of(TRIDENT_THROW);
  public static final Set<ItemAbility> DEFAULT_BRUSH_ACTIONS = of(BRUSH_BRUSH);
  public static final Set<ItemAbility> DEFAULT_FLINT_ACTIONS = of(FIRESTARTER_LIGHT);
  public static final Set<ItemAbility> DEFAULT_FIRECHARGE_ACTIONS = of(FIRESTARTER_LIGHT);
  public static final Set<ItemAbility> DEFAULT_SPYGLASS_ACTIONS = of(SPYGLASS_SCOPE);

  private ItemAbilities() {
  }

  private static Set<ItemAbility> of(ItemAbility... actions) {
    return Stream.of(actions).collect(Collectors.toCollection(Sets::newIdentityHashSet));
  }
}
