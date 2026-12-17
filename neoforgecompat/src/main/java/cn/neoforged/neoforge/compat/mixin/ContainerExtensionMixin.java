package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.Container;
import cn.neoforged.neoforge.common.extensions.ContainerExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：运行期把 {@link ContainerExtension} 挂到 {@link Container} 上。 */
@Mixin(Container.class)
public interface ContainerExtensionMixin extends ContainerExtension {
}
