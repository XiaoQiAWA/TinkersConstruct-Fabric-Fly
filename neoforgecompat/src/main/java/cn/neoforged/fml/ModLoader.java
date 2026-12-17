package cn.neoforged.fml;

import cn.neoforged.bus.api.Event;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

import java.util.function.Function;

/** NeoForge 兼容层：加载状态查询与事件触发。 */
public final class ModLoader {
  private ModLoader() {
  }

  /** 当前移植层没有延迟加载错误，始终返回 false。 */
  public static boolean hasErrors() {
    return false;
  }

  /**
   * 按模组容器触发一次模组总线事件。
   *
   * <p>NeoForge 会为每个模组各广播一次；兼容层共用一条模组总线，
   * 因此只针对当前活动模组广播一次，避免监听器收到重复事件。</p>
   */
  public static <T extends Event> void runEventGenerator(Function<ModContainer, T> eventGenerator) {
    T event = eventGenerator.apply(ModLoadingContext.get().getActiveContainer());
    NeoForgeRegistrationBridge.getOrCreateModBus().post(event);
  }
}
