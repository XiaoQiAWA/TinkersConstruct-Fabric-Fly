package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** 兼容层：注入到 {@link LootTable} 的 NeoForge 扩展。 */
public interface ILootTableExtension {
  Map<LootPool, String> POOL_NAMES = new WeakHashMap<>();

  /** 按名字查找战利品池；原版没有池名，这里只认识首个池的 {@code main} 别名。 */
  @Nullable
  default LootPool getPool(String name) {
    List<LootPool> pools = ((LootTable) this).pools;
    for (LootPool pool : pools) {
      if (name.equals(POOL_NAMES.get(pool))) {
        return pool;
      }
    }
    if (pools.isEmpty()) {
      return null;
    }
    return "main".equals(name) ? pools.getFirst() : null;
  }
}
