package cn.neoforged.neoforge.client.extensions;

import net.fabricmc.fabric.api.blockgetter.v2.FabricBlockGetter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import cn.neoforged.neoforge.model.data.ModelData;

/**
 * 兼容层：注入到 {@link BlockAndTintGetter} 的 NeoForge 扩展。
 *
 * <p>原版通过 Fabric 的 {@code getBlockEntityRenderData} 提供线程安全的渲染数据，
 * 语义与 NeoForge 的 {@code getModelData} 一致。</p>
 */
public interface IBlockAndTintGetterExtension {
  default ModelData getModelData(BlockPos pos) {
    Object data = ((FabricBlockGetter) (BlockAndTintGetter) this).getBlockEntityRenderData(pos);
    return data instanceof ModelData modelData ? modelData : ModelData.EMPTY;
  }
}
