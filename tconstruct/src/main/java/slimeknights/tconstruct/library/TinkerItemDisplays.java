package slimeknights.tconstruct.library;

import net.minecraft.world.item.ItemDisplayContext;

/**
 * Custom transform types used for tinkers item rendering.
 *
 * <p>NeoForge 允许通过可扩展枚举向 {@link ItemDisplayContext} 追加常量，Fabric 无法在运行时扩展枚举，
 * 因此这里退回到原版中最接近的上下文。现有数据没有为自定义上下文定义额外的 {@code display} 变换，
 * 所以退回 fallback 与上游行为一致。</p>
 */
public class TinkerItemDisplays {
  private TinkerItemDisplays() {}

  public static void init() {}

  /** Used by the melter and smeltery for display of items its melting */
  public static final ItemDisplayContext MELTER = ItemDisplayContext.NONE;
  /** Used by the part builder, crafting station, tinkers station, and tinker anvil */
  public static final ItemDisplayContext TABLE = ItemDisplayContext.NONE;
  /** Used by the casting table for item rendering */
  public static final ItemDisplayContext CASTING_TABLE = ItemDisplayContext.FIXED;
  /** Used by the casting basin for item rendering */
  public static final ItemDisplayContext CASTING_BASIN = ItemDisplayContext.NONE;
  /** Used by the fluid cannon for display of the item in front */
  public static final ItemDisplayContext FLUID_CANNON = ItemDisplayContext.FIXED;
  /** Used by throwing to allow adjusting the tool position */
  public static final ItemDisplayContext THROWN = ItemDisplayContext.FIXED;

}
