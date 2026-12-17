package cn.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;

import java.util.List;

/** NeoForge 兼容层：爆炸事件。 */
public abstract class ExplosionEvent extends Event {
  private final Level level;
  private final Explosion explosion;

  public ExplosionEvent(Level level, Explosion explosion) {
    this.level = level;
    this.explosion = explosion;
  }

  public Level getLevel() {
    return level;
  }

  public Explosion getExplosion() {
    return explosion;
  }

  /** 爆炸开始时触发，可取消以阻止爆炸。 */
  public static class Start extends ExplosionEvent implements ICancellableEvent {
    public Start(Level level, Explosion explosion) {
      super(level, explosion);
    }
  }

  /** 爆炸计算完受影响实体与方块后触发，可修改两个列表。 */
  public static class Detonate extends ExplosionEvent {
    private final List<Entity> entityList;
    private final List<BlockPos> affectedBlockPositions;

    public Detonate(Level level, Explosion explosion, List<Entity> entityList, List<BlockPos> affectedBlockPositions) {
      super(level, explosion);
      this.entityList = entityList;
      this.affectedBlockPositions = affectedBlockPositions;
    }

    public List<Entity> getAffectedEntities() {
      return entityList;
    }

    public List<BlockPos> getAffectedBlocks() {
      return affectedBlockPositions;
    }
  }
}
