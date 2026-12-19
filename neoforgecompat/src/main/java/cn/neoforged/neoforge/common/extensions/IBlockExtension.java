package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 兼容层：注入到 {@link Block} 的扩展。
 *
 * <p>只移植了匠魂实际使用的部分。</p>
 */
public interface IBlockExtension {
  private Block self() {
    return (Block) this;
  }

  default ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, @Nullable Player player) {
    return new ItemStack(state.getBlock().asItem());
  }

  @Nullable
  default Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
    return null;
  }

  @Nullable
  default PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
    return null;
  }

  default boolean isSlimeBlock(BlockState state) {
    return state.getBlock() == Blocks.SLIME_BLOCK;
  }

  default boolean isStickyBlock(BlockState state) {
    return state.getBlock() == Blocks.SLIME_BLOCK || state.getBlock() == Blocks.HONEY_BLOCK;
  }

  default boolean canStickTo(BlockState state, BlockState other) {
    if (state.getBlock() == Blocks.HONEY_BLOCK && other.getBlock() == Blocks.SLIME_BLOCK) {
      return false;
    }
    if (state.getBlock() == Blocks.SLIME_BLOCK && other.getBlock() == Blocks.HONEY_BLOCK) {
      return false;
    }
    return isStickyBlock(state) || isStickyBlock(other);
  }

  /** 该方块对实体的弹跳恢复系数。默认沿用原版方块属性（普通方块为 0）。 */
  default float getBounceRestitution() {
    return self().getBounceRestitution();
  }

  default float getBounceRestitution(Level level, BlockPos pos, BlockState blockState, Entity entity) {
    return getBounceRestitution();
  }

  @Nullable
  default PushReaction getPistonPushReaction(BlockState state) {
    return null;
  }

  default void onBlockPlacedBy(BlockPlaceContext context, Level level, BlockPos pos, BlockState state,
                               @Nullable Player player, ItemStack stack) {
  }
}
