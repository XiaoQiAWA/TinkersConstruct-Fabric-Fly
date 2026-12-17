package cn.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.bus.api.ICancellableEvent;

import javax.annotation.Nullable;

/** NeoForge 兼容层：生物经验掉落事件。 */
public class LivingExperienceDropEvent extends LivingEvent implements ICancellableEvent {
  @Nullable
  private final Player attackingPlayer;
  private final int originalExperiencePoints;
  private int droppedExperiencePoints;

  public LivingExperienceDropEvent(LivingEntity entity, @Nullable Player attackingPlayer, int originalExperience) {
    super(entity);
    this.attackingPlayer = attackingPlayer;
    this.originalExperiencePoints = this.droppedExperiencePoints = originalExperience;
  }

  public int getDroppedExperience() {
    return droppedExperiencePoints;
  }

  public void setDroppedExperience(int droppedExperience) {
    this.droppedExperiencePoints = droppedExperience;
  }

  @Nullable
  public Player getAttackingPlayer() {
    return attackingPlayer;
  }

  public int getOriginalExperience() {
    return originalExperiencePoints;
  }
}
