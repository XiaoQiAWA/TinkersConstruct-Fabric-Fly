package cn.neoforged.neoforge.compat;

import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDiscovery;
import cn.neoforged.neoforge.client.event.ModelEvent;
import cn.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import cn.neoforged.neoforge.client.model.standalone.StandaloneModelRegistry;
import cn.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 兼容层：独立模型（standalone models）的注册与烘焙。
 *
 * <p>对应 NeoForge 的 {@code StandaloneModelLoader}：在模型依赖发现阶段广播
 * {@link ModelEvent.RegisterStandalone}，把注册的模型作为根加入依赖图，
 * 随后在模型烘焙阶段使用同一个 {@link ModelBaker} 烘焙并写入 {@link StandaloneModelRegistry}。</p>
 */
public final class StandaloneModelCompat {
  private static final Logger LOGGER = LogManager.getLogger("NeoForgeCompat/StandaloneModels");
  /** 当前资源重载周期内注册的未烘焙独立模型。 */
  private static volatile Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> loadedModels = Map.of();

  private StandaloneModelCompat() {
  }

  /** 广播 {@code ModelEvent.RegisterStandalone}，记录注册结果并把模型加入依赖发现。 */
  public static void collectAndAddRoots(ModelDiscovery discovery) {
    Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models = new IdentityHashMap<>();
    NeoForgeRegistrationBridge.post(new ModelEvent.RegisterStandalone(models));
    StandaloneModelRegistry.clear();
    loadedModels = Collections.unmodifiableMap(models);
    for (UnbakedStandaloneModel<?> model : models.values()) {
      if (model != null) {
        discovery.addRoot(model);
      }
    }
  }

  /** 使用本次烘焙的 {@link ModelBaker} 烘焙所有已注册的独立模型。 */
  public static void bake(ModelBaker baker) {
    Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models = loadedModels;
    if (models.isEmpty()) {
      return;
    }
    for (Map.Entry<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> entry : models.entrySet()) {
      StandaloneModelKey<?> key = entry.getKey();
      try {
        Object baked = entry.getValue().bake(baker, key::getName);
        if (baked != null) {
          putUnchecked(key, baked);
        }
      } catch (Exception e) {
        LOGGER.warn("Unable to bake standalone model: '{}': {}", key.getName(), e);
      }
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void putUnchecked(StandaloneModelKey key, Object model) {
    StandaloneModelRegistry.put(key, model);
  }
}
