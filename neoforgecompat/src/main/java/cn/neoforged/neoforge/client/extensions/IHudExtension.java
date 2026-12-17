package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.gui.Hud;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 兼容层：注入到 {@link Hud} 的 NeoForge 扩展。
 *
 * <p>NeoForge 给 HUD 增加了左侧/右侧状态条高度字段，用于让模组在正确位置绘制覆盖层。
 * 原版没有对应字段，这里以旁表模拟，默认值为原版血条基线 39。</p>
 */
public interface IHudExtension {
  Map<Hud, int[]> HEIGHTS = new WeakHashMap<>();

  /** 左侧状态条当前高度。 */
  default int getLeftHeight() {
    int[] heights = HEIGHTS.get((Hud) this);
    return heights == null ? 39 : heights[0];
  }

  /** 右侧状态条当前高度。 */
  default int getRightHeight() {
    int[] heights = HEIGHTS.get((Hud) this);
    return heights == null ? 39 : heights[1];
  }

  /** 设置左侧状态条高度。 */
  default void setLeftHeight(int height) {
    HEIGHTS.computeIfAbsent((Hud) this, hud -> new int[] {39, 39})[0] = height;
  }

  /** 设置右侧状态条高度。 */
  default void setRightHeight(int height) {
    HEIGHTS.computeIfAbsent((Hud) this, hud -> new int[] {39, 39})[1] = height;
  }
}
