package slimeknights.mantle.mixin;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.mantle.fabric.extensions.ILevelExtension;

/** 为 {@link Level} 注入能力查询接口。 */
@Mixin(Level.class)
public abstract class LevelMixin implements ILevelExtension {
}
