package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import cn.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 桥接 {@code EnchantedEntityLootEvent} 到附魔数量加成战利品函数。 */
@Mixin(EnchantedCountIncreaseFunction.class)
public abstract class EnchantedCountIncreaseFunctionMixin {
  @Shadow
  @Final
  private Holder<Enchantment> enchantment;

  @ModifyVariable(method = "run", at = @At("STORE"), ordinal = 0)
  private int neocompat$modifyEnchantmentLevel(int level, ItemStack itemStack, LootContext context) {
    DamageSource source = context.getOptional(LootContextParams.DAMAGE_SOURCE);
    Entity target = context.getOptional(LootContextParams.THIS_ENTITY);
    if (source != null && target instanceof LivingEntity living) {
      EnchantedEntityLootEvent event = new EnchantedEntityLootEvent(living, source, this.enchantment, level);
      NeoForgeRegistrationBridge.post(event);
      return event.getEnchantmentLevel();
    }
    return level;
  }
}
