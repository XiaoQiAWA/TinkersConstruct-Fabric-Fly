package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.Level;
import cn.neoforged.neoforge.common.extensions.ILevelExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：运行期把 {@link ILevelExtension} 挂到 {@link Level} 上。 */
@Mixin(Level.class)
public abstract class LevelExtensionMixin implements ILevelExtension {
}
