package slimeknights.mantle.mixin;

import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.mantle.fabric.extensions.IBlockExtension;

/** 为方块注入工具改造接口。 */
@Mixin(Block.class)
public abstract class BlockMixin implements IBlockExtension {
}
