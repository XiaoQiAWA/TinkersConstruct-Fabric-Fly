package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import cn.neoforged.neoforge.client.extensions.IBlockAndTintGetterExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给方块与颜色查询接口补上 NeoForge 的 {@code getModelData}。 */
@Mixin(BlockAndTintGetter.class)
public interface BlockAndTintGetterMixin extends IBlockAndTintGetterExtension {
}
