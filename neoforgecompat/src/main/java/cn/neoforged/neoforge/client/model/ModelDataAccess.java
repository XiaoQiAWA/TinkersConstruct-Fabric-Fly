package cn.neoforged.neoforge.client.model;

import net.fabricmc.fabric.api.blockgetter.v2.FabricBlockGetter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import cn.neoforged.neoforge.model.data.ModelData;

/**
 * 兼容层：按位置读取方块模型的附带数据。
 *
 * <p>Fabric 通过 {@code FabricBlockGetter#getBlockEntityRenderData} 提供线程安全的
 * 方块实体渲染数据，语义与 NeoForge 的 {@code BlockGetter#getModelData} 一致。</p>
 */
public final class ModelDataAccess {
  private ModelDataAccess() {
  }

  public static ModelData get(BlockAndTintGetter level, BlockPos pos) {
    Object data = ((FabricBlockGetter) level).getBlockEntityRenderData(pos);
    return data instanceof ModelData modelData ? modelData : ModelData.EMPTY;
  }
}
