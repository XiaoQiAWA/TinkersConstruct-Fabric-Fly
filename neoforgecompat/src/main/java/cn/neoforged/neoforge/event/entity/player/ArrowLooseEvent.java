package cn.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：玩家松开弓时触发，可取消发射或调整蓄力时间。 */
public class ArrowLooseEvent extends PlayerEvent implements ICancellableEvent {
  private final ItemStack bow;
  private final Level level;
  private final boolean hasAmmo;
  private int charge;

  public ArrowLooseEvent(Player player, ItemStack bow, Level level, int charge, boolean hasAmmo) {
    super(player);
    this.bow = bow;
    this.level = level;
    this.charge = charge;
    this.hasAmmo = hasAmmo;
  }

  public ItemStack getBow() {
    return bow;
  }

  public Level getLevel() {
    return level;
  }

  public boolean hasAmmo() {
    return hasAmmo;
  }

  public int getCharge() {
    return charge;
  }

  public void setCharge(int charge) {
    this.charge = charge;
  }
}
