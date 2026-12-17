package cn.neoforged.neoforge.client.model;

import com.mojang.math.Quadrant;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import java.util.BitSet;

/**
 * NeoForge 兼容层：未烘焙模型的几何辅助方法。
 *
 * <p>原版 26.4 的 {@link BakedQuad.MaterialInfo} 与 {@code FaceBakery} 不支持逐面额外数据，
 * 因此 {@link ExtraFaceData} 中除发光等级外的信息会被忽略。</p>
 */
public final class UnbakedElementsHelper {
  private UnbakedElementsHelper() {
  }

  /** 按遮罩纹理形状生成物品面片，{@link Direction#NORTH}/{@link Direction#SOUTH} 仅覆盖不透光像素。 */
  public static QuadCollection bakeItemMaskQuads(ModelBaker baker, int layerIndex, Material.Baked maskMaterial,
                                                 Material.Baked outputMaterial, ModelState modelState) {
    return bakeItemMaskQuads(baker, layerIndex, maskMaterial, outputMaterial, modelState, ExtraFaceData.DEFAULT);
  }

  public static QuadCollection bakeItemMaskQuads(ModelBaker baker, int layerIndex, Material.Baked maskMaterial,
                                                 Material.Baked outputMaterial, ModelState modelState, ExtraFaceData faceData) {
    ModelBaker.Interner interner = baker.interner();
    BakedQuad.MaterialInfo outMaterialInfo = interner.materialInfo(BakedQuad.MaterialInfo.of(
        outputMaterial, outputMaterial.sprite().transparency(), layerIndex, null, faceData.lightEmission()));
    BakedQuad.MaterialInfo maskMaterialInfo = interner.materialInfo(BakedQuad.MaterialInfo.of(
        maskMaterial, maskMaterial.sprite().transparency(), -1, null, 0));

    QuadCollection.Builder builder = new QuadCollection.Builder();
    SpriteContents spriteContents = maskMaterialInfo.sprite().contents();
    int width = spriteContents.width();
    int height = spriteContents.height();
    BitSet bits = new BitSet(width * height);

    spriteContents.getUniqueFrames().forEach(frame -> {
      for (int x = 0; x < width; x++) {
        for (int y = 0; y < height; y++) {
          if (!spriteContents.isTransparent(frame, x, y)) {
            bits.set(x + y * width);
          }
        }
      }
    });

    for (int y = 0; y < height; y++) {
      int xStart = -1;
      for (int x = 0; x < width; x++) {
        boolean opaque = bits.get(x + y * width);
        if (opaque == (xStart == -1)) {
          if (xStart == -1) {
            xStart = x;
            continue;
          }

          int yEnd = y + 1;
          expand:
          for (; yEnd < height; yEnd++) {
            for (int x2 = xStart; x2 <= x; x2++) {
              if (!bits.get(x2 + yEnd * width)) {
                break expand;
              }
            }
          }

          for (int i = xStart; i < x; i++) {
            for (int j = y; j < yEnd; j++) {
              bits.clear(i + j * width);
            }
          }

          Vector3f from = new Vector3f(16 * xStart / (float) width, 16 - 16 * yEnd / (float) height, 7.5F);
          Vector3f to = new Vector3f(16 * x / (float) width, 16 - 16 * y / (float) height, 8.5F);
          CuboidFace.UVs northUvs = FaceBakery.defaultFaceUV(from, to, Direction.NORTH);
          CuboidFace.UVs southUvs = FaceBakery.defaultFaceUV(from, to, Direction.SOUTH);
          builder.addUnculledFace(FaceBakery.bakeQuad(interner, from, to, northUvs, Quadrant.R0, outMaterialInfo,
              Direction.SOUTH, modelState, null));
          builder.addUnculledFace(FaceBakery.bakeQuad(interner, from, to, southUvs, Quadrant.R0, outMaterialInfo,
              Direction.NORTH, modelState, null));

          xStart = -1;
        }
      }
    }
    QuadCollection baked = builder.build();
    FaceDataStore.applyQuadColor(baked, faceData.color());
    return baked;
  }
}
