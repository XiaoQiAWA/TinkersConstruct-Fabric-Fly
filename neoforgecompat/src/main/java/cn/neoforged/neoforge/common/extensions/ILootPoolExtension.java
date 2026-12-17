package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;

import javax.annotation.Nullable;
import java.util.List;

/** 兼容层：注入到 {@link LootPool} 的 NeoForge 扩展。 */
public interface ILootPoolExtension {
  /** 替换该池的全部条目；运行期由 {@code LootPoolMixin} 覆盖。 */
  default void setEntries(List<LootPoolEntryContainer> entries) {
    throw new AssertionError("Implemented in LootPoolMixin");
  }

  /** 池名（若有）。 */
  @Nullable
  default String getName() {
    return ILootTableExtension.POOL_NAMES.get((LootPool) this);
  }

  /** 设置池名。 */
  default void setName(String name) {
    ILootTableExtension.POOL_NAMES.put((LootPool) this, name);
  }
}
