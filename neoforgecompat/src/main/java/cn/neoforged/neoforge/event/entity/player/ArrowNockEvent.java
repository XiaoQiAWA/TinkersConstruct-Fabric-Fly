package cn.neoforged.neoforge.event.entity.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：玩家拉弓/准备发射时触发。
 *
 * <p>{@code action} 为 {@code null} 表示沿用原版逻辑。</p>
 */
public class ArrowNockEvent extends PlayerEvent {
  private final ItemStack bow;
  private final InteractionHand hand;
  private final Level level;
  private final boolean hasAmmo;
  @Nullable
  private InteractionResult action;

  public ArrowNockEvent(Player player, ItemStack bow, InteractionHand hand, Level level, boolean hasAmmo) {
    super(player);
    this.bow = bow;
    this.hand = hand;
    this.level = level;
    this.hasAmmo = hasAmmo;
  }

  public ItemStack getBow() {
    return bow;
  }

  public InteractionHand getHand() {
    return hand;
  }

  public Level getLevel() {
    return level;
  }

  public boolean hasAmmo() {
    return hasAmmo;
  }

  @Nullable
  public InteractionResult getAction() {
    return action;
  }

  public void setAction(@Nullable InteractionResult action) {
    this.action = action;
  }
}
