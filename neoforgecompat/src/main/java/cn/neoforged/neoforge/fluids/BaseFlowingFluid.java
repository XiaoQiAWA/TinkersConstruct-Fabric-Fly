package cn.neoforged.neoforge.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/** NeoForge 兼容层：可流动流体的基础实现。 */
public class BaseFlowingFluid extends FlowingFluid {
  public static final int DEFAULT_SLOPE_FIND_DISTANCE = 4;
  public static final int DEFAULT_DROP_OFF = 1;
  public static final int DEFAULT_TICK_DELAY = 5;

  @Nullable
  private final Supplier<? extends LiquidBlock> block;

  public BaseFlowingFluid(Fluid.Properties properties, @Nullable Supplier<? extends LiquidBlock> block) {
    super(properties);
    this.block = block;
  }

  @Override
  protected boolean canConvertToSource(ServerLevel level) {
    return false;
  }

  @Override
  protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
    BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
    Block.dropResources(state, level, pos, blockEntity);
  }

  @Override
  protected int getSlopeFindDistance(LevelReader world) {
    return DEFAULT_SLOPE_FIND_DISTANCE;
  }

  @Override
  protected int getDropOff(LevelReader world) {
    return DEFAULT_DROP_OFF;
  }

  @Override
  protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
    return direction == Direction.DOWN && !other.is(this);
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return DEFAULT_TICK_DELAY;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    if (block != null) {
      return block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
    return Blocks.AIR.defaultBlockState();
  }
}
