package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.EnumMap;

/** 让生物死亡时掉落的装备能被 LivingDropsEvent 捕获。 */
@Mixin(EntityEquipment.class)
public abstract class EntityEquipmentMixin {
  @Shadow
  @Final
  private EnumMap<EquipmentSlot, ItemStack> items;

  @Inject(method = "dropAll", at = @At("HEAD"), cancellable = true)
  private void neocompat$captureDropAll(LivingEntity dropper, CallbackInfo ci) {
    Collection<ItemEntity> capture = ((IEntityExtension) dropper).captureDrops();
    if (capture == null) {
      return;
    }
    for (ItemStack item : this.items.values()) {
      ItemEntity drop = dropper.createItemStackToDrop(item, true, false);
      if (drop != null) {
        capture.add(drop);
      }
    }
    ((EntityEquipment) (Object) this).clear();
    ci.cancel();
  }
}
