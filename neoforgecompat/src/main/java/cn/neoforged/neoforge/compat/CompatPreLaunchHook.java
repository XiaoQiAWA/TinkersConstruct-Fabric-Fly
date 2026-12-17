package cn.neoforged.neoforge.compat;

/**
 * 兼容层：供依赖模组在 Fabric 的 preLaunch 阶段提前加载类。
 *
 * <p>NeoForge 的延迟注册需要在原版注册表冻结前完成，因此依赖模组应在
 * {@code fabric.mod.json} 的 {@code neoforgeapi-fabric:prelaunch} 入口点中实现本接口，
 * 并在其中触发自身注册器类的类初始化。</p>
 */
public interface CompatPreLaunchHook {
  void onCompatPreLaunch();
}
