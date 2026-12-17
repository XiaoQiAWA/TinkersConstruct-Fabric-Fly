package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import cn.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：运行期把 {@link IBlockEntityRendererExtension} 挂到 {@link BlockEntityRenderer} 上。 */
@Mixin(BlockEntityRenderer.class)
public interface BlockEntityRendererExtensionMixin<T> extends IBlockEntityRendererExtension<T> {
}
