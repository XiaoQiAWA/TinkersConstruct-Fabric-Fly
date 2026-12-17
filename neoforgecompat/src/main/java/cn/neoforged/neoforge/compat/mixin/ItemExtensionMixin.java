package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.item.Item;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：运行期把 {@link IItemExtension} 挂到 {@link Item} 上（Loom 注入只在编译期生效）。 */
@Mixin(Item.class)
public abstract class ItemExtensionMixin implements IItemExtension {
}
