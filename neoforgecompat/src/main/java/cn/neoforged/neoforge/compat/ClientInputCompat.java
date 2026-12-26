package cn.neoforged.neoforge.compat;

import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;
import cn.neoforged.neoforge.client.event.InputEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** 兼容层：客户端点击输入（攻击/使用/选取）事件触发工具。 */
public final class ClientInputCompat {
  private ClientInputCompat() {
  }

  /** 广播 {@code InputEvent.InteractionKeyMappingTriggered}。 */
  public static InputEvent.InteractionKeyMappingTriggered onClickInput(int button, KeyMapping keyMapping, InteractionHand hand) {
    InputEvent.InteractionKeyMappingTriggered event = new InputEvent.InteractionKeyMappingTriggered(button, keyMapping, hand);
    NeoForgeRegistrationBridge.post(event);
    return event;
  }
}
