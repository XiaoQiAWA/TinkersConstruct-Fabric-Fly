package cn.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * NeoForge 兼容层：方块能力缓存。
 *
 * <p>Fabric 没有能力失效通知机制，因此这里不做缓存，每次查询都重新解析，
 * 保证行为正确（性能开销很小）。</p>
 */
public final class BlockCapabilityCache<T, C> {
  private final BlockCapability<T, C> capability;
  private final ServerLevel level;
  private final BlockPos pos;
  private final C context;
  private final BooleanSupplier isValid;

  public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
    return create(capability, level, pos, context, () -> true, () -> {});
  }

  public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context,
                                                         BooleanSupplier isValid, Runnable invalidationListener) {
    return new BlockCapabilityCache<>(capability, level, pos.immutable(), context, isValid, invalidationListener);
  }

  private BlockCapabilityCache(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context,
                               BooleanSupplier isValid, Runnable invalidationListener) {
    this.capability = capability;
    this.level = level;
    this.pos = pos;
    this.context = context;
    this.isValid = isValid;
  }

  public ServerLevel level() {
    return level;
  }

  public BlockPos pos() {
    return pos;
  }

  public C context() {
    return context;
  }

  @Nullable
  public T getCapability() {
    if (!isValid.getAsBoolean()) {
      return null;
    }
    if (!level.isLoaded(pos)) {
      return null;
    }
    return capability.getCapability(level, pos, null, null, context);
  }
}
