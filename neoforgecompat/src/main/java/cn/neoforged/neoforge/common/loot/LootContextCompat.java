package cn.neoforged.neoforge.common.loot;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * NeoForge 兼容层：记录当前战利品上下文对应的战利品表 id。
 *
 * <p>原版 {@link LootContext} 没有该信息，兼容层在应用全局战利品修改器时写入。</p>
 */
public final class LootContextCompat {
  private static final ThreadLocal<Identifier> QUERIED_LOOT_TABLE = new ThreadLocal<>();
  private static final Map<LootContext, Identifier> CONTEXT_LOOT_TABLES =
    Collections.synchronizedMap(new WeakHashMap<>());

  public static void setQueriedLootTableId(@Nullable Identifier id) {
    if (id == null) {
      QUERIED_LOOT_TABLE.remove();
    } else {
      QUERIED_LOOT_TABLE.set(id);
    }
  }

  /** 按上下文记录查询的战利品表 ID，避免嵌套抽取时互相覆盖。 */
  public static void setQueriedLootTableId(LootContext context, @Nullable Identifier id) {
    if (id == null) {
      CONTEXT_LOOT_TABLES.remove(context);
    } else {
      CONTEXT_LOOT_TABLES.put(context, id);
    }
  }

  @Nullable
  public static Identifier getQueriedLootTableId(LootContext context) {
    Identifier id = CONTEXT_LOOT_TABLES.get(context);
    return id != null ? id : QUERIED_LOOT_TABLE.get();
  }

  private LootContextCompat() {
  }
}
