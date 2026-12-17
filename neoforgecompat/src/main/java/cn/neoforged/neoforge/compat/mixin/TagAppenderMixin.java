package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.data.tags.TagAppender;
import cn.neoforged.neoforge.common.extensions.ITagAppenderExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给标签写入器补上批量添加方法。 */
@Mixin(TagAppender.class)
public interface TagAppenderMixin<T> extends ITagAppenderExtension<T> {
}
