package cn.neoforged.neoforge.common;

import net.minecraft.world.entity.ai.attributes.Attribute;

/** NeoForge 兼容层：布尔属性，0 表示关闭、1 表示开启。 */
public class BooleanAttribute extends Attribute {
  public BooleanAttribute(String descriptionId, boolean defaultValue) {
    super(descriptionId, defaultValue ? 1 : 0);
  }

  @Override
  public double sanitizeValue(double value) {
    if (Double.isNaN(value)) {
      return 0;
    }
    return value > 0 ? 1 : 0;
  }
}
