package cn.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;

import java.util.List;

/** NeoForge 兼容层：爆炸击退速度事件，可取消或改写速度。 */
public class ExplosionKnockbackEvent extends Event implements ICancellableEvent {
  private final Explosion explosion;
  private final Entity affectedEntity;
  private final List<BlockPos> affectedBlocks;
  private Vec3 knockbackVelocity;

  public ExplosionKnockbackEvent(Explosion explosion, Entity affectedEntity, Vec3 knockbackVelocity, List<BlockPos> affectedBlocks) {
    this.explosion = explosion;
    this.affectedEntity = affectedEntity;
    this.knockbackVelocity = knockbackVelocity;
    this.affectedBlocks = affectedBlocks;
  }

  public Explosion getExplosion() {
    return explosion;
  }

  public Entity getAffectedEntity() {
    return affectedEntity;
  }

  public Vec3 getKnockbackVelocity() {
    return knockbackVelocity;
  }

  /** 参与者可改写击退速度。 */
  public void setKnockbackVelocity(Vec3 knockbackVelocity) {
    this.knockbackVelocity = knockbackVelocity;
  }

  public List<BlockPos> getAffectedBlocks() {
    return affectedBlocks;
  }
}
