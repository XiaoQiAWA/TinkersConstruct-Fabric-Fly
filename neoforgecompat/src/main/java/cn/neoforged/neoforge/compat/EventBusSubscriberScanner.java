package cn.neoforged.neoforge.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import cn.neoforged.api.distmarker.Dist;
import cn.neoforged.bus.api.IEventBus;
import cn.neoforged.fml.common.EventBusSubscriber;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * 兼容层：扫描依赖本兼容层的模组中的 {@link EventBusSubscriber} 类并注册到对应事件总线。
 *
 * <p>NeoForge 在启动时自动完成该扫描；Fabric 没有等效机制，因此在初始化阶段
 * 遍历相关模组的类路径，仅加载带注解的类。</p>
 */
public final class EventBusSubscriberScanner {
  private static final Logger LOGGER = LogManager.getLogger("NeoForgeCompat/Events");
  private static final String COMPAT_ID = "neoforgeapi-fabric";

  private EventBusSubscriberScanner() {
  }

  public static void scan(boolean client) {
    IEventBus modBus = NeoForgeRegistrationBridge.getOrCreateModBus();
    int count = 0;
    for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
      if (!usesCompat(mod)) {
        continue;
      }
      for (Path root : mod.getRootPaths()) {
        count += scanRoot(root, client, modBus);
      }
    }
    LOGGER.info("Registered {} @EventBusSubscriber classes", count);
  }

  private static boolean usesCompat(ModContainer mod) {
    if (mod.getMetadata().getId().equals(COMPAT_ID)) {
      return true;
    }
    return mod.getMetadata().getDependencies().stream()
        .anyMatch(dependency -> dependency.getModId().equals(COMPAT_ID));
  }

  private static int scanRoot(Path root, boolean client, IEventBus modBus) {
    if (Files.isDirectory(root)) {
      try (Stream<Path> stream = Files.walk(root)) {
        List<Path> classes = stream
            .filter(path -> path.toString().endsWith(".class"))
            .toList();
        int count = 0;
        for (Path path : classes) {
          String name = root.relativize(path).toString().replace('\\', '/');
          count += registerClass(className(name), client, modBus);
        }
        return count;
      } catch (IOException e) {
        LOGGER.warn("Failed to scan {}", root, e);
        return 0;
      }
    }
    if (Files.isRegularFile(root) && root.toString().endsWith(".jar")) {
      return scanJar(root, client, modBus);
    }
    return 0;
  }

  private static int scanJar(Path jarPath, boolean client, IEventBus modBus) {
    int count = 0;
    try (JarFile jar = new JarFile(jarPath.toFile())) {
      var entries = jar.entries();
      while (entries.hasMoreElements()) {
        JarEntry entry = entries.nextElement();
        if (!entry.getName().endsWith(".class")) {
          continue;
        }
        count += registerClass(className(entry.getName()), client, modBus);
      }
    } catch (IOException e) {
      LOGGER.warn("Failed to scan {}", jarPath, e);
    }
    return count;
  }

  private static String className(String path) {
    return path.substring(0, path.length() - ".class".length()).replace('/', '.');
  }

  private static int registerClass(String name, boolean client, IEventBus modBus) {
    if (name.endsWith("module-info") || name.endsWith("package-info") || name.contains("$")) {
      return 0;
    }
    try {
      Class<?> clazz = Class.forName(name, false, EventBusSubscriberScanner.class.getClassLoader());
      EventBusSubscriber annotation = clazz.getAnnotation(EventBusSubscriber.class);
      if (annotation == null || !matchesDist(annotation.value(), client)) {
        return 0;
      }
      IEventBus bus = annotation.bus() == EventBusSubscriber.Bus.MOD ? modBus : NeoForge.EVENT_BUS;
      bus.register(clazz);
      return 1;
    } catch (Throwable throwable) {
      // 忽略无法加载的类（例如可选依赖缺失）
      return 0;
    }
  }

  private static boolean matchesDist(Dist[] dists, boolean client) {
    return Arrays.stream(dists).anyMatch(dist -> dist == (client ? Dist.CLIENT : Dist.DEDICATED_SERVER));
  }
}
