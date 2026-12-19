package cn.neoforged.neoforge.client.model;

import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 兼容层：逐面额外数据的旁表。
 *
 * <p>原版 26.4 的 {@link CuboidFace} 是固定记录，无法携带颜色/发光等信息，
 * 因此用身份表把数据挂在面片或元素对象上，渲染时由 Mixin 取用。</p>
 */
public final class FaceDataStore {
  /** 不染色的白色顶点颜色 */
  public static final int WHITE = 0xFFFFFFFF;
  /** 面片/元素对象 -> 逐面数据，使用身份比较避免记录相等性干扰。 */
  private static final Map<Object, ExtraFaceData> DATA = Collections.synchronizedMap(new IdentityHashMap<>());

  private FaceDataStore() {
  }

  /** 绑定逐面数据并返回该面片。 */
  public static CuboidFace withFaceData(CuboidFace face, @Nullable ExtraFaceData data) {
    if (data != null) {
      DATA.put(face, data);
    }
    return face;
  }

  /** 读取逐面数据，缺失时返回默认值。 */
  public static ExtraFaceData faceData(@Nullable CuboidFace face) {
    if (face == null) {
      return ExtraFaceData.DEFAULT;
    }
    return DATA.getOrDefault(face, ExtraFaceData.DEFAULT);
  }

  /** 绑定整元素数据并返回该元素。 */
  public static CuboidModelElement withElementData(CuboidModelElement element, @Nullable ExtraFaceData data) {
    if (data != null) {
      DATA.put(element, data);
    }
    return element;
  }

  /** 读取整元素数据，缺失时返回默认值。 */
  public static ExtraFaceData elementData(@Nullable CuboidModelElement element) {
    if (element == null) {
      return ExtraFaceData.DEFAULT;
    }
    return DATA.getOrDefault(element, ExtraFaceData.DEFAULT);
  }

  /** 合并原数据与覆盖数据，返回新的逐面数据。 */
  public static ExtraFaceData merge(@Nullable ExtraFaceData original, int color, int luminosity) {
    ExtraFaceData base = original == null ? ExtraFaceData.DEFAULT : original;
    return new ExtraFaceData(color, luminosity == -1 ? base.lightEmission() : luminosity, base.ambientOcclusion());
  }

  /* 烘焙结果的颜色 */

  /** 烘焙后的面片 -> 顶点颜色；原版 {@link BakedQuad} 没有颜色字段，渲染期由 Mixin 取用。 */
  private static final Map<net.minecraft.client.resources.model.geometry.BakedQuad, Integer> QUAD_COLORS =
    Collections.synchronizedMap(new IdentityHashMap<>());

  /** 把颜色记录到烘焙结果的所有面片上；白色表示不需要染色。 */
  public static void applyQuadColor(net.minecraft.client.resources.model.geometry.QuadCollection quads, int color) {
    if (color == -1 || color == WHITE) {
      return;
    }
    for (net.minecraft.client.resources.model.geometry.BakedQuad quad : quads.getAll()) {
      QUAD_COLORS.put(quad, color);
    }
  }

  /** 把颜色记录到单个烘焙面片。 */
  public static void applyQuadColor(net.minecraft.client.resources.model.geometry.BakedQuad quad, int color) {
    if (color == -1 || color == WHITE) {
      return;
    }
    QUAD_COLORS.put(quad, color);
  }

  /** 读取面片颜色，缺失时返回白色。 */
  public static int quadColor(net.minecraft.client.resources.model.geometry.BakedQuad quad) {
    Integer color = QUAD_COLORS.get(quad);
    return color == null ? WHITE : color;
  }
}
