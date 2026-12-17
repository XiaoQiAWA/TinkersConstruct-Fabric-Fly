package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 兼容层：方块物品放置成功后调用 NeoForge 的 {@code onBlockPlacedBy} 扩展。 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
  @Inject(method = "place", at = @At("RETURN"))
  private void neocompat$onBlockPlacedBy(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
    InteractionResult result = cir.getReturnValue();
    if (result == null || !result.consumesAction()) {
      return;
    }
    BlockPos pos = context.getClickedPos();
    BlockState state = context.getLevel().getBlockState(pos);
    ItemStack stack = context.getItemInHand();
    ((IItemExtension) (Object) this).onBlockPlacedBy(context, context.getLevel(), pos, state,
      context.getPlayer(), stack);
  }
}
