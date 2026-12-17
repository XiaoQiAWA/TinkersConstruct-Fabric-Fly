package cn.neoforged.fml.event.lifecycle;

import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：通用初始化事件。 */
public class FMLCommonSetupEvent extends Event {
  public void enqueueWork(Runnable runnable) {
    runnable.run();
  }
}
