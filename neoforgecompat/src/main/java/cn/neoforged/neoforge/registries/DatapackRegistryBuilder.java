package cn.neoforged.neoforge.registries;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryValidator;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * 兼容层：数据包注册表构建器。
 *
 * <p>对应 NeoForge 的 {@code DatapackRegistryBuilder}，最终通过 Fabric 的动态注册表 API 注册。</p>
 */
public final class DatapackRegistryBuilder<T> {
  private final boolean reloadable;
  @Nullable
  private ResourceKey<Registry<T>> key;
  @Nullable
  private Codec<T> codec;
  @Nullable
  private Codec<T> networkCodec;
  private RegistryValidator<T> validator = RegistryValidator.none();
  private Consumer<NewDatapackRegistryEvent.RegistryBuilder<T>> configurator = _ -> {};

  DatapackRegistryBuilder(boolean reloadable) {
    this.reloadable = reloadable;
  }

  public DatapackRegistryBuilder<T> key(ResourceKey<Registry<T>> key) {
    this.key = key;
    return this;
  }

  public DatapackRegistryBuilder<T> codec(Codec<T> codec) {
    this.codec = codec;
    return this;
  }

  public DatapackRegistryBuilder<T> networkCodec(Codec<T> networkCodec) {
    if (reloadable) {
      throw new IllegalArgumentException("Reloadable datapack registries cannot be synced");
    }
    this.networkCodec = networkCodec;
    return this;
  }

  public DatapackRegistryBuilder<T> validator(RegistryValidator<T> validator) {
    this.validator = validator;
    return this;
  }

  public DatapackRegistryBuilder<T> configurator(Consumer<NewDatapackRegistryEvent.RegistryBuilder<T>> configurator) {
    this.configurator = configurator;
    return this;
  }

  NewDatapackRegistryEvent.RegistryData<T> build() {
    Objects.requireNonNull(key, "No registry key specified");
    Objects.requireNonNull(codec, "No loading codec specified");
    return new NewDatapackRegistryEvent.RegistryData<>(key, codec, networkCodec, validator, configurator);
  }
}
