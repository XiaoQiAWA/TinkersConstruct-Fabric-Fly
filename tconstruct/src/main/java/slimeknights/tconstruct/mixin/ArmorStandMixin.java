package slimeknights.tconstruct.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.gadgets.entity.FancyArmorStandEntity;

/**
 * 原版 {@code brokenByPlayer} 为私有方法无法被装饰盔甲架覆写，这里替换玩家破坏时的掉落物，
 * 掉落装饰盔甲架自身物品并保留原版 {@code brokenByAnything} 的装备掉落与音效，行为与原版 NeoForge 版一致。
 */
@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin {
  @Redirect(
    method = "brokenByPlayer",
    at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"
    )
  )
  private void tconstruct$fancyDrop(Level level, BlockPos pos, ItemStack vanillaStack) {
    ArmorStand self = (ArmorStand) (Object) this;
    if (self instanceof FancyArmorStandEntity fancy) {
      ItemStack stack = new ItemStack(fancy.getStandItem());
      if (fancy.hasCustomName()) {
        stack.set(DataComponents.CUSTOM_NAME, fancy.getCustomName());
      }
      Block.popResource(level, pos, stack);
    } else {
      Block.popResource(level, pos, vanillaStack);
    }
  }
}
