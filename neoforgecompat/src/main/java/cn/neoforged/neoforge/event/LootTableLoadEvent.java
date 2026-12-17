package cn.neoforged.neoforge.event;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootTable;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：战利品表加载事件。 */
public class LootTableLoadEvent extends Event {
  private final Identifier name;
  private final LootTable table;

  public LootTableLoadEvent(Identifier name, LootTable table) {
    this.name = name;
    this.table = table;
  }

  public Identifier getName() {
    return name;
  }

  public LootTable getTable() {
    return table;
  }
}
