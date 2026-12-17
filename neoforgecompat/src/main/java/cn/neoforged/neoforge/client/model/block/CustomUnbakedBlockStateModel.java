package cn.neoforged.neoforge.client.model.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

/**
 * NeoForge 兼容层：模组自定义的未烘焙方块状态模型。
 *
 * <p>编解码器需通过 {@code NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE} 注册。</p>
 */
public interface CustomUnbakedBlockStateModel extends BlockStateModel.Unbaked {
  MapCodec<? extends CustomUnbakedBlockStateModel> codec();
}
