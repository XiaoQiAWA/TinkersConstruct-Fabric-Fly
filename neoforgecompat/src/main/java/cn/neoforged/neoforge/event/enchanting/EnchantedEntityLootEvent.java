package cn.neoforged.neoforge.event.enchanting;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import cn.neoforged.neoforge.event.entity.living.LivingEvent;

/** NeoForge 兼容层：实体掉落物附魔等级查询事件。 */
public class EnchantedEntityLootEvent extends LivingEvent {
  private final DamageSource damageSource;
  private final Holder<Enchantment> enchantment;
  private int enchantmentLevel;

  public EnchantedEntityLootEvent(LivingEntity entity, DamageSource damageSource, Holder<Enchantment> enchantment, int enchantmentLevel) {
    super(entity);
    this.damageSource = damageSource;
    this.enchantment = enchantment;
    this.enchantmentLevel = enchantmentLevel;
  }

  public DamageSource getDamageSource() {
    return damageSource;
  }

  public Holder<Enchantment> getEnchantment() {
    return enchantment;
  }

  public int getEnchantmentLevel() {
    return enchantmentLevel;
  }

  public void setEnchantmentLevel(int enchantmentLevel) {
    if (enchantmentLevel < 0) {
      throw new IllegalArgumentException("Enchantment level cannot be negative");
    }
    this.enchantmentLevel = enchantmentLevel;
  }

  public net.minecraft.world.entity.Entity getAttacker() {
    return damageSource.getEntity();
  }
}
