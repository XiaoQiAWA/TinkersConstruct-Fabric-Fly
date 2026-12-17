package cn.neoforged.neoforge.client.model.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.Map;
import java.util.function.Supplier;

/**
 * NeoForge 兼容层：完全接管某个 blockstate 文件的模型定义。
 */
public interface CustomBlockModelDefinition {
  Map<BlockState, BlockStateModel.UnbakedRoot> instantiate(StateDefinition<Block, BlockState> states,
                                                           Supplier<String> sourceSupplier);

  MapCodec<? extends CustomBlockModelDefinition> codec();
}
