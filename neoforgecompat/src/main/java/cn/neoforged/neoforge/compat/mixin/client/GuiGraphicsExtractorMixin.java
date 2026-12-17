package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import cn.neoforged.neoforge.client.extensions.IGuiGraphicsExtractorExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给 GUI 图形提取器补上渲染状态提交入口。 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin implements IGuiGraphicsExtractorExtension {
}
