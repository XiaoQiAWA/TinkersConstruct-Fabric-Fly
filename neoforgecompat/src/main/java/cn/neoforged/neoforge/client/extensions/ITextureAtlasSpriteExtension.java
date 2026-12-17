package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** 兼容层：注入到 {@link TextureAtlasSprite} 的 NeoForge 扩展。 */
public interface ITextureAtlasSpriteExtension {
  /** 返回指定帧、指定坐标像素的 ARGB 值。 */
  default int getPixelARGB(int frameIndex, int x, int y) {
    return ((TextureAtlasSprite) this).contents().originalImage.getPixel(x, y);
  }
}
