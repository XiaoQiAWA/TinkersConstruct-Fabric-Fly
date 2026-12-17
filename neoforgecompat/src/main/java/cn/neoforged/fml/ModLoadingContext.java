package cn.neoforged.fml;

import java.util.Optional;

/** NeoForge 兼容层：当前活动模组容器。 */
public final class ModLoadingContext {
  private static final ModLoadingContext INSTANCE = new ModLoadingContext();
  private static final ThreadLocal<cn.neoforged.fml.ModContainer> ACTIVE = new ThreadLocal<>();

  private ModLoadingContext() {
  }

  public static ModLoadingContext get() {
    return INSTANCE;
  }

  public cn.neoforged.fml.ModContainer getActiveContainer() {
    cn.neoforged.fml.ModContainer container = ACTIVE.get();
    if (container != null) {
      return container;
    }
    // 默认回退到 Mantle 自身，避免早期注册代码空指针。
    return cn.neoforged.fml.ModContainer.forId("mantle")
      .orElseThrow(() -> new IllegalStateException("No active mod container"));
  }

  /** 供依赖模组初始化时切换当前容器。 */
  public static void setActiveContainer(cn.neoforged.fml.ModContainer container) {
    if (container == null) {
      ACTIVE.remove();
    } else {
      ACTIVE.set(container);
    }
  }

  public static void withModId(String modId, Runnable action) {
    Optional<cn.neoforged.fml.ModContainer> previous = Optional.ofNullable(ACTIVE.get());
    ACTIVE.set(cn.neoforged.fml.ModContainer.forId(modId).orElse(null));
    try {
      action.run();
    } finally {
      if (previous.isPresent()) {
        ACTIVE.set(previous.get());
      } else {
        ACTIVE.remove();
      }
    }
  }
}
