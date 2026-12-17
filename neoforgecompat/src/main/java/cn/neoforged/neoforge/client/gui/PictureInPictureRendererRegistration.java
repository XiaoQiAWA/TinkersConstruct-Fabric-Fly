package cn.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

import java.util.function.Supplier;

/**
 * NeoForge 兼容层：画中画渲染器注册项。
 *
 * <p>把渲染器工厂与它支持的渲染状态类型绑定在一起。</p>
 */
public record PictureInPictureRendererRegistration<T extends PictureInPictureRenderState>(
    Class<T> stateClass, Supplier<PictureInPictureRenderer<T>> factory) {
}
