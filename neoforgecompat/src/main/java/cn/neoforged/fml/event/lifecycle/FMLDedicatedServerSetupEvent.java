package cn.neoforged.fml.event.lifecycle;

import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：专用服务器初始化事件。 */
public class FMLDedicatedServerSetupEvent extends Event {
  public void enqueueWork(Runnable runnable) {
    runnable.run();
  }
}
