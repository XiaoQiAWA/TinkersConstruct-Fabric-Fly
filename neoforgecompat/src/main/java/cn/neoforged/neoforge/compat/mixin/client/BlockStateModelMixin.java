package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import cn.neoforged.neoforge.client.extensions.IBlockStateModelExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给方块状态模型补上带位置的面片收集方法。 */
@Mixin(BlockStateModel.class)
public interface BlockStateModelMixin extends IBlockStateModelExtension {
}
