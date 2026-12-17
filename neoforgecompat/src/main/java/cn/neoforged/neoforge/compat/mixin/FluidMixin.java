package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.material.Fluid;
import cn.neoforged.neoforge.common.extensions.IFluidExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期把 NeoForge 的流体扩展接口挂到原版流体上。 */
@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidExtension {
}
