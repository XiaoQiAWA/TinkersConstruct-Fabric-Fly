package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.item.Item;
import cn.neoforged.neoforge.common.extensions.ITooltipContextExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给物品提示上下文补上 NeoForge 的 {@code level()}。 */
@Mixin(Item.TooltipContext.class)
public interface TooltipContextMixin extends ITooltipContextExtension {
}
