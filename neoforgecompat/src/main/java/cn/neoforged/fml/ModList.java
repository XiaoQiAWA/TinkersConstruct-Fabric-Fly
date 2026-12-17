package cn.neoforged.fml;

import java.util.Optional;

/** NeoForge 兼容层：已加载模组列表。 */
public final class ModList {
  private static final ModList INSTANCE = new ModList();

  private ModList() {
  }

  public static ModList get() {
    return INSTANCE;
  }

  public boolean isLoaded(String modId) {
    return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
  }

  public Optional<? extends cn.neoforged.fml.ModContainer> getModContainerById(String modId) {
    return cn.neoforged.fml.ModContainer.forId(modId);
  }

  /** 遍历所有已加载模组容器，返回每次调用的结果。 */
  public <T> java.util.List<T> applyForEachModContainer(java.util.function.Function<cn.neoforged.fml.ModContainer, T> function) {
    return net.fabricmc.loader.api.FabricLoader.getInstance().getAllMods().stream()
        .map(cn.neoforged.fml.ModContainer::new)
        .map(function)
        .toList();
  }
}
