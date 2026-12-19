package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容层：活塞的粘性判定交给方块扩展。
 *
 * <p>原版硬编码只认 {@code minecraft:slime_block} 与 {@code minecraft:honey_block}，
 * NeoForge 改为询问方块的 {@code canStickTo}。匠魂的黏液块、黏钢块依赖该入口才能被活塞带动。</p>
 */
@Mixin(PistonStructureResolver.class)
public abstract class PistonStructureResolverMixin {
  /** 原版 isSticky 硬编码只认黏液块与蜂蜜块，这里改为询问方块的 isStickyBlock 扩展。 */
  @Inject(method = "isSticky", at = @At("HEAD"), cancellable = true)
  private static void neocompat$isSticky(BlockState state, CallbackInfoReturnable<Boolean> cir) {
    cir.setReturnValue(((IBlockExtension) state.getBlock()).isStickyBlock(state));
  }

  /** 与 NeoForge 一致：双方都允许黏连时才视为可互相带动。 */
  @Inject(method = "canStickToEachOther", at = @At("HEAD"), cancellable = true)
  private static void neocompat$canStickTo(BlockState state, BlockState other, CallbackInfoReturnable<Boolean> cir) {
    cir.setReturnValue(((IBlockExtension) state.getBlock()).canStickTo(state, other)
      && ((IBlockExtension) other.getBlock()).canStickTo(other, state));
  }
}
