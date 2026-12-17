package cn.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** NeoForge 兼容层：实体离开世界事件。 */
public class EntityLeaveLevelEvent extends EntityEvent {
  private final Level level;

  public EntityLeaveLevelEvent(Entity entity, Level level) {
    super(entity);
    this.level = level;
  }

  public Level getLevel() {
    return level;
  }
}
