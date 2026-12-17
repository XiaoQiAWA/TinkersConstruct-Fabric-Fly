package cn.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：方块相关事件。 */
public abstract class BlockEvent extends Event {
  private final Level level;
  private final BlockPos pos;
  private final BlockState state;

  public BlockEvent(Level level, BlockPos pos, BlockState state) {
    this.level = level;
    this.pos = pos;
    this.state = state;
  }

  public Level getLevel() {
    return level;
  }

  public BlockPos getPos() {
    return pos;
  }

  public BlockState getState() {
    return state;
  }

  /** 玩家破坏方块前触发，可取消以阻止破坏。 */
  public static class BreakEvent extends BlockEvent implements ICancellableEvent {
    @Nullable
    private final Player player;
    private int exp;

    public BreakEvent(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
      super(level, pos, state);
      this.player = player;
      this.exp = -1;
    }

    @Nullable
    public Player getPlayer() {
      return player;
    }

    /** 本次破坏掉落的经验，0 表示不掉落。 */
    public int getExpToDrop() {
      return exp;
    }

    public void setExpToDrop(int exp) {
      this.exp = exp;
    }
  }

  /** 实体放置方块时触发，可取消放置。 */
  public static class EntityPlaceEvent extends Event implements ICancellableEvent {
    private final cn.neoforged.neoforge.common.util.BlockSnapshot blockSnapshot;
    private final net.minecraft.core.Direction direction;
    @Nullable
    private final Entity entity;

    public EntityPlaceEvent(cn.neoforged.neoforge.common.util.BlockSnapshot blockSnapshot,
                            net.minecraft.core.Direction direction,
                            @Nullable Entity entity) {
      this.blockSnapshot = blockSnapshot;
      this.direction = direction;
      this.entity = entity;
    }

    public cn.neoforged.neoforge.common.util.BlockSnapshot getBlockSnapshot() {
      return blockSnapshot;
    }

    public net.minecraft.core.Direction getFace() {
      return direction;
    }

    @Nullable
    public Entity getEntity() {
      return entity;
    }
  }
}
