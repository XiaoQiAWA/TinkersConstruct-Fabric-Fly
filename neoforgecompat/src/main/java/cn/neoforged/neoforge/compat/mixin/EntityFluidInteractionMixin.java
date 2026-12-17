package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.EntityFluidInteraction;
import cn.neoforged.neoforge.common.extensions.IEntityFluidInteractionExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给实体流体交互补上按流体查询的方法。 */
@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin implements IEntityFluidInteractionExtension {
}
