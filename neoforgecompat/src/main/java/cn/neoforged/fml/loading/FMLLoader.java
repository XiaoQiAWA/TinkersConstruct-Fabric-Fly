package cn.neoforged.fml.loading;

import net.fabricmc.loader.api.FabricLoader;

/** 兼容层：NeoForge 的加载器入口。 */
public final class FMLLoader {
  private static final FMLLoader CURRENT = new FMLLoader();

  private FMLLoader() {}

  public static FMLLoader getCurrent() {
    return CURRENT;
  }

  /** 是否处于生产环境。 */
  public boolean isProduction() {
    return !FabricLoader.getInstance().isDevelopmentEnvironment();
  }

  /** 是否处于开发环境。 */
  public boolean isDevelopment() {
    return FabricLoader.getInstance().isDevelopmentEnvironment();
  }
}
