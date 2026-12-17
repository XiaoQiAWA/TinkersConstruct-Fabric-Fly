package cn.neoforged.fml;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.ModMetadata;

import java.util.Locale;
import java.util.Optional;

/**
 * NeoForge 兼容层：模组容器。
 *
 * <p>包装 Fabric 的 {@link net.fabricmc.loader.api.ModContainer}，提供 NeoForge 的若干查询方法。</p>
 */
public class ModContainer {
  private final net.fabricmc.loader.api.ModContainer handle;

  public ModContainer(net.fabricmc.loader.api.ModContainer handle) {
    this.handle = handle;
  }

  public String getModId() {
    return handle.getMetadata().getId();
  }

  /** 该模组的命名空间，默认为模组 id。 */
  public String getNamespace() {
    return getModId();
  }

  public ModInfo getModInfo() {
    return new ModInfo(handle.getMetadata());
  }

  public net.fabricmc.loader.api.ModContainer fabric() {
    return handle;
  }

  /** 兼容层：返回模组事件总线。 */
  public cn.neoforged.bus.api.IEventBus getEventBus() {
    return cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.getOrCreateModBus();
  }

  /** 注册配置：立即加载（或创建）对应 TOML 文件。 */
  public void registerConfig(cn.neoforged.fml.config.ModConfig.Type type, cn.neoforged.neoforge.common.ModConfigSpec spec) {
    registerConfig(type, spec, getModId() + "-" + type.name().toLowerCase(Locale.ROOT) + ".toml");
  }

  public void registerConfig(cn.neoforged.fml.config.ModConfig.Type type, cn.neoforged.neoforge.common.ModConfigSpec spec, String fileName) {
    spec.load(FabricLoader.getInstance().getConfigDir().resolve(fileName));
  }

  /** 便捷方法：按模组 id 查找容器。 */
  public static Optional<ModContainer> forId(String modId) {
    return FabricLoader.getInstance().getModContainer(modId).map(ModContainer::new);
  }

  /** 元数据视图。 */
  public static class ModInfo {
    private final ModMetadata metadata;

    public ModInfo(ModMetadata metadata) {
      this.metadata = metadata;
    }

    public String getModId() {
      return metadata.getId();
    }

    public String getDisplayName() {
      return metadata.getName();
    }

    public String getDescription() {
      return metadata.getDescription();
    }

    public String getVersion() {
      return metadata.getVersion().getFriendlyString();
    }
  }
}
