package cn.neoforged.fml.loading;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import cn.neoforged.api.distmarker.Dist;

/** NeoForge 兼容层：运行环境。 */
public final class FMLEnvironment {
  public static final Dist dist = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT ? Dist.CLIENT : Dist.DEDICATED_SERVER;
  public static final boolean production = true;
  public static final boolean development = false;

  private FMLEnvironment() {
  }

  public static Dist getDist() {
    return dist;
  }
}
