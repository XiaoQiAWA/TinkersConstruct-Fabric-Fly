package cn.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import cn.neoforged.bus.api.ICancellableEvent;

import java.util.Collection;

/** NeoForge 兼容层：生物死亡掉落事件。 */
public class LivingDropsEvent extends LivingEvent implements ICancellableEvent {
  private final DamageSource source;
  private final Collection<ItemEntity> drops;
  private final boolean recentlyHit;

  public LivingDropsEvent(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops, boolean recentlyHit) {
    super(entity);
    this.source = source;
    this.drops = drops;
    this.recentlyHit = recentlyHit;
  }

  public DamageSource getSource() {
    return source;
  }

  public Collection<ItemEntity> getDrops() {
    return drops;
  }

  public boolean isRecentlyHit() {
    return recentlyHit;
  }
}
