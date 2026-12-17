package cn.neoforged.neoforge.registries;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryValidator;
import cn.neoforged.bus.api.Event;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 兼容层：数据包注册表创建事件。
 *
 * <p>注册请求会转发到 Fabric 的动态注册表 API；
 * 注册表加载完成后的 configurator 回调暂不提供。</p>
 */
public class NewDatapackRegistryEvent extends Event {
  private final List<RegistryData<?>> worldRegistries = new ArrayList<>();
  private final List<RegistryData<?>> reloadableRegistries = new ArrayList<>();

  public <T> void worldRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec) {
    worldRegistry(registryKey, codec, null);
  }

  public <T> void worldRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec, @Nullable Codec<T> networkCodec) {
    worldRegistries.add(new RegistryData<>(registryKey, codec, networkCodec, RegistryValidator.none(), _ -> {}));
  }

  public <T> void worldRegistry(Consumer<DatapackRegistryBuilder<T>> builderConsumer) {
    DatapackRegistryBuilder<T> builder = new DatapackRegistryBuilder<>(false);
    builderConsumer.accept(builder);
    worldRegistries.add(builder.build());
  }

  public <T> void reloadableRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec) {
    reloadableRegistries.add(new RegistryData<>(registryKey, codec, null, RegistryValidator.none(), _ -> {}));
  }

  public <T> void reloadableRegistry(Consumer<DatapackRegistryBuilder<T>> builderConsumer) {
    DatapackRegistryBuilder<T> builder = new DatapackRegistryBuilder<>(true);
    builderConsumer.accept(builder);
    reloadableRegistries.add(builder.build());
  }

  /** 转发到 Fabric 的动态注册表注册。 */
  void process() {
    for (RegistryData<?> data : worldRegistries) {
      registerWorld(data);
    }
    for (RegistryData<?> data : reloadableRegistries) {
      registerReloadable(data);
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void registerWorld(RegistryData<?> data) {
    RegistryBuilder builder = new RegistryBuilder();
    data.configurator().accept(builder);
    DatapackRegistryBake.record((ResourceKey) data.key(), builder.bakeCallbacks());
    DynamicRegistries.register((ResourceKey) data.key(), (Codec) data.codec());
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void registerReloadable(RegistryData<?> data) {
    RegistryBuilder builder = new RegistryBuilder();
    data.configurator().accept(builder);
    DatapackRegistryBake.record((ResourceKey) data.key(), builder.bakeCallbacks());
    DynamicRegistries.registerReloadable((ResourceKey) data.key(), (Codec) data.codec());
  }

  /** 注册表构建回调参数。 */
  public static final class RegistryBuilder<T> {
    private final List<cn.neoforged.neoforge.registries.callback.BakeCallback<T>> bakeCallbacks = new ArrayList<>();

    /** 注册烘焙完成回调。 */
    public RegistryBuilder<T> onBake(cn.neoforged.neoforge.registries.callback.BakeCallback<T> callback) {
      bakeCallbacks.add(callback);
      return this;
    }

    /** 已注册的烘焙回调。 */
    public List<cn.neoforged.neoforge.registries.callback.BakeCallback<T>> bakeCallbacks() {
      return bakeCallbacks;
    }
  }

  record RegistryData<T>(ResourceKey<Registry<T>> key, Codec<T> codec, @Nullable Codec<T> networkCodec,
                         RegistryValidator<T> validator, Consumer<RegistryBuilder<T>> configurator) {
  }
}
