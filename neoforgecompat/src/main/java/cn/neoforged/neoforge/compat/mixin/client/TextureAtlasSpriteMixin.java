package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import cn.neoforged.neoforge.client.extensions.ITextureAtlasSpriteExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给贴图精灵补上像素查询方法。 */
@Mixin(TextureAtlasSprite.class)
public abstract class TextureAtlasSpriteMixin implements ITextureAtlasSpriteExtension {
}
