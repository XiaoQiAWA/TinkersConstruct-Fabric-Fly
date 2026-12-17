package cn.neoforged.neoforge.compat.mixin.client;

import cn.neoforged.neoforge.client.model.block.BlockStateModelHooks;
import cn.neoforged.neoforge.client.model.block.CustomBlockModelDefinition;
import com.mojang.serialization.Codec;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.function.Supplier;

/** 支持整个 blockstate 文件使用 NeoForge 的自定义定义。 */
@Mixin(BlockStateModelDispatcher.class)
public abstract class BlockStateModelDispatcherMixin {
  @Shadow
  @Final
  @Mutable
  private static Codec<BlockStateModelDispatcher> CODEC;

  @Inject(method = "<clinit>", at = @At("TAIL"))
  private static void neocompat$replaceCodec(CallbackInfo callback) {
    CODEC = BlockStateModelHooks.definitionCodec();
  }

  @Inject(method = "instantiate", at = @At("HEAD"), cancellable = true)
  private void neocompat$instantiate(StateDefinition<Block, BlockState> states, Supplier<String> source,
                                     CallbackInfoReturnable<Map<BlockState, BlockStateModel.UnbakedRoot>> callback) {
    BlockStateModelDispatcher dispatcher = (BlockStateModelDispatcher) (Object) this;
    CustomBlockModelDefinition definition = BlockStateModelHooks.definition(dispatcher);
    if (definition != null) {
      BlockStateModelHooks.clearDefinition(dispatcher);
      callback.setReturnValue(definition.instantiate(states, source));
    }
  }
}
