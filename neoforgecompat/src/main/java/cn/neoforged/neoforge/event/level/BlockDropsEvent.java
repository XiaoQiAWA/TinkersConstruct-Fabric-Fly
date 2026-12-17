package cn.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.bus.api.ICancellableEvent;

import javax.annotation.Nullable;
import java.util.List;

/** NeoForge 兼容层：方块掉落事件。 */
public class BlockDropsEvent extends cn.neoforged.bus.api.Event implements ICancellableEvent {
  private final ServerLevel level;
  private final BlockPos pos;
  private final BlockState state;
  @Nullable
  private final BlockEntity blockEntity;
  private final List<ItemEntity> drops;
  @Nullable
  private final Entity breaker;
  private final ItemStack tool;
  private int experience;
  private boolean canceled;

  public BlockDropsEvent(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity,
                         List<ItemEntity> drops, @Nullable Entity breaker, ItemStack tool, int experience) {
    this.level = level;
    this.pos = pos;
    this.state = state;
    this.blockEntity = blockEntity;
    this.drops = drops;
    this.breaker = breaker;
    this.tool = tool;
    this.experience = experience;
  }

  public List<ItemEntity> getDrops() {
    return drops;
  }

  @Nullable
  public BlockEntity getBlockEntity() {
    return blockEntity;
  }

  @Nullable
  public Entity getBreaker() {
    return breaker;
  }

  public ItemStack getTool() {
    return tool;
  }

  public ServerLevel getLevel() {
    return level;
  }

  public BlockPos getPos() {
    return pos;
  }

  public BlockState getState() {
    return state;
  }

  public int getDroppedExperience() {
    return experience;
  }

  public void setDroppedExperience(int experience) {
    if (experience < 0) {
      throw new IllegalArgumentException("May not set a negative experience drop.");
    }
    this.experience = experience;
  }

  @Override
  public boolean isCanceled() {
    return canceled;
  }

  @Override
  public void setCanceled(boolean canceled) {
    this.canceled = canceled;
  }
}
