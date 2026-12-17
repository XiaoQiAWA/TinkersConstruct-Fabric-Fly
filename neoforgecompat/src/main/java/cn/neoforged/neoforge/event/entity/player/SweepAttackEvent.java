package cn.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * NeoForge 兼容层：玩家横扫攻击事件。
 *
 * <p>在计算横扫前触发，允许参与者改变本次攻击是否会横扫。</p>
 */
public class SweepAttackEvent extends PlayerEvent {
  private final Entity target;
  private final boolean vanillaSweeping;
  private boolean sweeping;

  public SweepAttackEvent(Player player, Entity target, boolean sweeping) {
    super(player);
    this.target = target;
    this.sweeping = this.vanillaSweeping = sweeping;
  }

  public Entity getTarget() {
    return target;
  }

  public boolean isSweeping() {
    return sweeping;
  }

  public void setSweeping(boolean sweeping) {
    this.sweeping = sweeping;
  }

  /** 原版判定结果。 */
  public boolean isVanillaSweeping() {
    return vanillaSweeping;
  }
}
