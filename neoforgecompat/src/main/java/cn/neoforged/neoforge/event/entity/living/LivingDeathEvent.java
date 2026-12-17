package cn.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：生物死亡事件。 */
public class LivingDeathEvent extends LivingEvent implements ICancellableEvent {
  private final DamageSource source;

  public LivingDeathEvent(LivingEntity entity, DamageSource source) {
    super(entity);
    this.source = source;
  }

  public DamageSource getSource() {
    return source;
  }
}
