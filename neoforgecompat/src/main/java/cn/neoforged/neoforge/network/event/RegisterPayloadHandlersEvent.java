package cn.neoforged.neoforge.network.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.neoforge.network.registration.PayloadRegistrar;

/** NeoForge 兼容层：payload 注册事件。 */
public class RegisterPayloadHandlersEvent extends Event {
  public PayloadRegistrar registrar(String version) {
    return new PayloadRegistrar(version);
  }
}
