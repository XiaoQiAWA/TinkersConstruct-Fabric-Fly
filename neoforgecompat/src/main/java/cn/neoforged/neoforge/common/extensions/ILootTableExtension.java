package cn.neoforged.neoforge.common.extensions;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/** 兼容层：注入到 {@link LootTable} 的 NeoForge 扩展。 */
public interface ILootTableExtension {
  Map<LootPool, String> POOL_NAMES = new WeakHashMap<>();
  Map<LootTable, Identifier> LOOT_TABLE_IDS = Collections.synchronizedMap(new WeakHashMap<>());
  Identifier UNKNOWN_LOOT_TABLE = Identifier.fromNamespaceAndPath("neoforge", "unknown_loot_table");

  /** 记录战利品表注册 ID（注册表加载时写入）。 */
  default LootTable setLootTableId(Identifier id) {
    LOOT_TABLE_IDS.put((LootTable) this, Objects.requireNonNull(id));
    return (LootTable) this;
  }

  /** 获取战利品表 ID，未知时返回固定的 unknown_loot_table。 */
  default Identifier getLootTableId() {
    Identifier id = LOOT_TABLE_IDS.get((LootTable) this);
    return id != null ? id : UNKNOWN_LOOT_TABLE;
  }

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
