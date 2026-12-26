package cn.neoforged.neoforge.compat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.level.Level;
import cn.neoforged.neoforge.compat.TeleportCompat;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：记录触发随机传送的消耗物品，供后续广播 {@code EntityTeleportEvent.ItemConsumption}。 */
@Mixin(TeleportRandomlyConsumeEffect.class)
public abstract class TeleportRandomlyConsumeEffectMixin {
  @WrapMethod(method = "apply")
  private boolean neocompat$applyWithConsumedStack(Level level, ItemStack stack, LivingEntity user,
                                                   Operation<Boolean> original) {
    return TeleportCompat.withConsumedStack(stack, () -> original.call(level, stack, user));
  }
}
