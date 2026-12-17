package cn.neoforged.neoforge.common;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * NeoForge 兼容层：以百分比显示的属性。
 *
 * <p>仅保留 Mantle 及依赖模组使用到的构造与取值范围语义。</p>
 */
public class PercentageAttribute extends RangedAttribute {
  protected final double scaleFactor;

  public PercentageAttribute(String descriptionId, double defaultValue, double min, double max, double scaleFactor) {
    super(descriptionId, defaultValue, min, max);
    this.scaleFactor = scaleFactor;
  }

  public PercentageAttribute(String descriptionId, double defaultValue, double min, double max) {
    this(descriptionId, defaultValue, min, max, 100);
  }

  public double getScaleFactor() {
    return scaleFactor;
  }
}
