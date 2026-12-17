package cn.neoforged.neoforge.event;

import net.minecraft.core.RegistryAccess;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：标签更新事件。 */
public class TagsUpdatedEvent extends Event {
  private final RegistryAccess registries;

  public TagsUpdatedEvent(RegistryAccess registries) {
    this.registries = registries;
  }

  public RegistryAccess getRegistries() {
    return registries;
  }

  public boolean shouldUpdateStaticData() {
    return true;
  }
}
