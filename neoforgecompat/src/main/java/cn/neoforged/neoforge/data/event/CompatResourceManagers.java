package cn.neoforged.neoforge.data.event;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 兼容层：数据生成期间可用的资源管理器。
 *
 * <p>Fabric 的数据生成入口没有提供 NeoForge 那样的多重资源管理器，
 * 这里用原版资源包加所有模组根目录拼一个资源管理器。</p>
 */
final class CompatResourceManagers {
  private static ResourceManager serverData;
  private static ResourceManager clientResources;

  private CompatResourceManagers() {
  }

  static synchronized ResourceManager serverData() {
    if (serverData == null) {
      List<PackResources> packs = new ArrayList<>();
      packs.add(ServerPacksSource.createVanillaPackSource().fullResources());
      addModRoots(packs, "data");
      serverData = new MultiPackResourceManager(PackType.SERVER_DATA, packs);
    }
    return serverData;
  }

  /** 客户端资源：原版客户端资源包 + 各模组的 assets。 */
  static synchronized ResourceManager clientResources() {
    if (clientResources == null) {
      List<PackResources> packs = new ArrayList<>();
      net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
      if (minecraft != null && minecraft.getVanillaPackResources() != null) {
        packs.add(minecraft.getVanillaPackResources().fullResources());
      }
      addModRoots(packs, "assets");
      clientResources = new MultiPackResourceManager(PackType.CLIENT_RESOURCES, packs);
    }
    return clientResources;
  }

  /**
   * 把模组的根路径加入资源包列表。
   *
   * <p>开发环境下模组有多个根路径（类目录、资源目录），需要全部加入才能读到有效资源。</p>
   */
  private static void addModRoots(List<PackResources> packs, String requiredDir) {
    for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
      for (Path root : mod.getRootPaths()) {
        if (!Files.isDirectory(root.resolve(requiredDir))
          && !Files.isDirectory(root.resolve("data"))
          && !Files.isDirectory(root.resolve("assets"))) {
          continue;
        }
        PackLocationInfo info = new PackLocationInfo("mod/" + mod.getMetadata().getId() + "/" + packs.size(),
          Component.empty(), PackSource.BUILT_IN, Optional.empty());
        packs.add(new PathPackResources(info, root));
      }
    }
  }
}
