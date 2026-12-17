package cn.neoforged.neoforge.common;

import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * 兼容层：NeoForge 通过补丁给 {@link ShapedRecipePattern} 增加了静态配方尺寸限制。
 *
 * <p>Java 无法通过接口注入向已有类添加静态方法，因此这里提供等价的静态访问器，
 * 供依赖模组在移植时调用。</p>
 */
public final class ShapedRecipePatternCompat {
  private static int maxWidth = 3;
  private static int maxHeight = 3;

  private ShapedRecipePatternCompat() {}

  public static int getMaxWidth() {
    return maxWidth;
  }

  public static int getMaxHeight() {
    return maxHeight;
  }

  public static void setCraftingSize(int width, int height) {
    if (maxWidth < width) {
      maxWidth = width;
    }
    if (maxHeight < height) {
      maxHeight = height;
    }
  }
}
