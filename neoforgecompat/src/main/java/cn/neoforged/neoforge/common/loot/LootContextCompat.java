package cn.neoforged.neoforge.common.loot;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 兼容层：记录当前战利品上下文对应的战利品表 id。
 *
 * <p>原版 {@link LootContext} 没有该信息，兼容层通过 {@code LootTableMixin} 在抽取时写入。</p>
 */
public final class LootContextCompat {
  private static final ThreadLocal<Identifier> QUERIED_LOOT_TABLE = new ThreadLocal<>();

  public static void setQueriedLootTableId(@Nullable Identifier id) {
    if (id == null) {
      QUERIED_LOOT_TABLE.remove();
    } else {
      QUERIED_LOOT_TABLE.set(id);
    }
  }

  @Nullable
  public static Identifier getQueriedLootTableId(LootContext context) {
    return QUERIED_LOOT_TABLE.get();
  }

  private LootContextCompat() {
  }
}
