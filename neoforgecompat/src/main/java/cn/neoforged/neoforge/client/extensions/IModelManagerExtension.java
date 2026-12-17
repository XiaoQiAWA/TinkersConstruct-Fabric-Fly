package cn.neoforged.neoforge.client.extensions;

import cn.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import cn.neoforged.neoforge.client.model.standalone.StandaloneModelRegistry;
import org.jetbrains.annotations.Nullable;

/** NeoForge 兼容层：ModelManager 的扩展，提供独立模型查询。 */
public interface IModelManagerExtension {
  @Nullable
  default <T> T getStandaloneModel(StandaloneModelKey<T> key) {
    return StandaloneModelRegistry.get(key);
  }
}
