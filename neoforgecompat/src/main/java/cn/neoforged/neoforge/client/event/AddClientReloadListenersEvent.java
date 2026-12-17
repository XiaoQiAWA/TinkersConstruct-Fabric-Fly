package cn.neoforged.neoforge.client.event;

import cn.neoforged.neoforge.event.SortedReloadListenerEvent;

/**
 * NeoForge 兼容层：客户端重载监听器注册事件。
 *
 * <p>Fabric 侧由 {@code ReloadListenerRegistrar} 在客户端资源管理器创建前桥接。</p>
 */
public class AddClientReloadListenersEvent extends SortedReloadListenerEvent {
  public AddClientReloadListenersEvent() {
  }
}
