package cn.neoforged.neoforge.common;

import cn.neoforged.bus.api.EventBus;
import cn.neoforged.bus.api.IEventBus;

/** NeoForge 兼容层：全局事件总线。 */
public final class NeoForge {
  public static final IEventBus EVENT_BUS = new EventBus();

  private NeoForge() {
  }
}
