package cn.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** NeoForge 兼容层：方块能力。 */
public final class BlockCapability<T, C> {
  private final String name;
  private final Map<Block, BlockCapabilityProvider<T, C>> providers = new ConcurrentHashMap<>();
  private final Map<net.minecraft.world.level.block.entity.BlockEntityType<?>, BlockEntityCapabilityProvider<?, T, C>> blockEntityProviders =
      new ConcurrentHashMap<>();

  public BlockCapability(String name) {
    this.name = name;
  }

  /** 创建带上下文参数的能力。 */
  public static <T, C> BlockCapability<T, C> create(net.minecraft.resources.Identifier name, Class<T> type, Class<C> contextType) {
    return new BlockCapability<>(name.toString());
  }

  /** 创建以面方向为上下文的能力。 */
  public static <T> BlockCapability<T, net.minecraft.core.Direction> createSided(net.minecraft.resources.Identifier name, Class<T> type) {
    return new BlockCapability<>(name.toString());
  }

  /** 创建无上下文参数的能力。 */
  public static <T> BlockCapability<T, Void> createVoid(net.minecraft.resources.Identifier name, Class<T> type) {
    return new BlockCapability<>(name.toString());
  }

  public String getName() {
    return name;
  }

  /** 兼容层：运行期无法取得泛型实参，返回 Object.class 以便 {@code cast} 直接通过。 */
  @SuppressWarnings("unchecked")
  public Class<T> typeClass() {
    return (Class<T>) Object.class;
  }

  public void register(Block block, BlockCapabilityProvider<T, C> provider) {
    providers.put(block, provider);
  }

  /** 按方块实体类型注册能力提供者。 */
  public <E extends net.minecraft.world.level.block.entity.BlockEntity> void registerBlockEntity(
      net.minecraft.world.level.block.entity.BlockEntityType<? extends E> type, BlockEntityCapabilityProvider<E, T, C> provider) {
    blockEntityProviders.put(type, provider);
  }

  @SuppressWarnings("unchecked")
  @Nullable
  public T getCapability(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
    if (state == null) {
      state = level.getBlockState(pos);
    }
    if (blockEntity == null) {
      blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
    }
    if (blockEntity != null) {
      BlockEntityCapabilityProvider<BlockEntity, T, C> entityProvider =
          (BlockEntityCapabilityProvider<BlockEntity, T, C>) blockEntityProviders.get(blockEntity.getType());
      if (entityProvider != null) {
        return entityProvider.getCapability(blockEntity, context);
      }
    }
    BlockCapabilityProvider<T, C> provider = providers.get(state.getBlock());
    if (provider == null) {
      return null;
    }
    return provider.getCapability(level, pos, state, blockEntity, context);
  }

  @Override
  public String toString() {
    return "BlockCapability[" + name + "]";
  }
}
