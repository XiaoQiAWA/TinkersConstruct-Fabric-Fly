package slimeknights.mantle.client;

import net.fabricmc.api.ClientModInitializer;

/**
 * Mantle 的 Fabric 客户端入口。
 *
 * <p>客户端监听器由兼容层扫描 {@code @EventBusSubscriber(Dist.CLIENT)} 注册，
 * 客户端注册表事件由兼容层在 {@code Minecraft} 构造前广播，因此这里无需额外操作。</p>
 */
public final class MantleClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
  }
}
