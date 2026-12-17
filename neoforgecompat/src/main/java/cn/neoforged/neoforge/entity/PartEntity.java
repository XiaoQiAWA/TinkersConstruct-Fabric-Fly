package cn.neoforged.neoforge.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** NeoForge 兼容层：多部件实体的子部件。 */
public abstract class PartEntity<T extends Entity> extends Entity {
  public PartEntity(EntityType<?> type, Level level) {
    super(type, level);
  }

  public abstract T getParent();
}
