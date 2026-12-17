package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

/**
 * 兼容层：注入到 {@link GuiGraphicsExtractor} 的 NeoForge 扩展。
 *
 * <p>原版把 GUI 元素渲染状态缓存在私有字段中，NeoForge 开放了提交入口。</p>
 */
public interface IGuiGraphicsExtractorExtension {
  /** 提交任意 GUI 元素渲染状态。 */
  default void submitGuiElementRenderState(GuiElementRenderState state) {
    ((GuiGraphicsExtractor) this).guiRenderState.addGuiElement(state);
  }
}
