package cn.neoforged.neoforge.event;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.bus.api.Event;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 兼容层：向已有方块实体类型追加有效方块。
 *
 * <p>原版的 {@code validBlocks} 在构造时固定，因此这里单独保存额外方块，
 * 由 {@code BlockEntityTypeMixin} 在 {@code isValid} 中一并判断。</p>
 */
public class BlockEntityTypeAddBlocksEvent extends Event {
  private static final Map<BlockEntityType<?>, Set<Block>> EXTRA = new IdentityHashMap<>();

  public void modify(BlockEntityType<?> type, Block... blocks) {
    Set<Block> extra = EXTRA.computeIfAbsent(type, key -> new LinkedHashSet<>());
    Collections.addAll(extra, blocks);
  }

  /** 查询某个方块状态是否属于该方块实体类型（含追加方块）。 */
  public static boolean isValidExtra(BlockEntityType<?> type, BlockState state) {
    Set<Block> extra = EXTRA.get(type);
    return extra != null && extra.contains(state.getBlock());
  }
}
