package cn.neoforged.fml.event.lifecycle;

import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：客户端初始化事件。 */
public class FMLClientSetupEvent extends Event {
  public void enqueueWork(Runnable runnable) {
    runnable.run();
  }
}
