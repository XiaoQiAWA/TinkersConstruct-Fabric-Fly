package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

/** 让玩家死亡时清空的背包物品能被 LivingDropsEvent 捕获。 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {
  @Shadow
  @Final
  private Player player;

  @Redirect(method = "dropAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
  private boolean neocompat$captureDrop(Level level, Entity entity) {
    Collection<ItemEntity> capture = ((IEntityExtension) this.player).captureDrops();
    if (capture != null) {
      capture.add((ItemEntity) entity);
      return true;
    }
    return level.addFreshEntity(entity);
  }
}
