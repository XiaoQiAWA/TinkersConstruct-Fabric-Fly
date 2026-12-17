package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.block.FluidModel;
import cn.neoforged.neoforge.client.extensions.IFluidModelExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期把 NeoForge 的液体模型扩展接口挂到原版液体模型上。 */
@Mixin(FluidModel.class)
public interface FluidModelMixin extends IFluidModelExtension {
}
