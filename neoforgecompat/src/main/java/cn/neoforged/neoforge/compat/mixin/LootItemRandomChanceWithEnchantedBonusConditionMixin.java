package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import cn.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 桥接 {@code EnchantedEntityLootEvent} 到附魔几率加成战利品条件。 */
@Mixin(LootItemRandomChanceWithEnchantedBonusCondition.class)
public abstract class LootItemRandomChanceWithEnchantedBonusConditionMixin {
  @ModifyVariable(method = "test", at = @At("STORE"), ordinal = 0)
  private int neocompat$modifyEnchantmentLevel(int level, LootContext context) {
    DamageSource source = context.getOptional(LootContextParams.DAMAGE_SOURCE);
    Entity target = context.getOptional(LootContextParams.THIS_ENTITY);
    if (source != null && target instanceof LivingEntity living) {
      EnchantedEntityLootEvent event = new EnchantedEntityLootEvent(living, source,
          ((LootItemRandomChanceWithEnchantedBonusCondition) (Object) this).enchantment(), level);
      NeoForgeRegistrationBridge.post(event);
      return event.getEnchantmentLevel();
    }
    return level;
  }
}
