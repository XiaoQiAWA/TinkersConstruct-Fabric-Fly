package cn.neoforged.neoforge.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * 兼容层入口点：在原版启动前加载依赖模组的注册器类。
 *
 * <p>原版注册表在 {@code Bootstrap} 后立即冻结，因此必须在此阶段完成类初始化，
 * 让 {@code DeferredRegister} 的条目进入待写入队列。</p>
 */
public final class CompatPreLaunch implements PreLaunchEntrypoint {
  @Override
  public void onPreLaunch() {
    cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.addBootstrap(
        cn.neoforged.neoforge.common.NeoForgeMod::init);
    for (CompatPreLaunchHook hook : FabricLoader.getInstance().getEntrypoints("neoforgeapi-fabric:prelaunch", CompatPreLaunchHook.class)) {
      hook.onCompatPreLaunch();
    }
  }
}
