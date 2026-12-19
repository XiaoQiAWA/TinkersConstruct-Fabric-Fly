package cn.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import cn.neoforged.neoforge.common.util.ValueIOSerializable;

import javax.annotation.Nullable;
import java.util.function.Function;
import java.util.function.Supplier;

/** NeoForge 兼容层：实体/方块实体附件类型。 */
public class AttachmentType<T> {
  private final Function<Object, T> factory;
  @Nullable
  private final Codec<T> codec;
  @Nullable
  private final StreamCodec<RegistryFriendlyByteBuf, T> syncCodec;
  private final boolean copyOnDeath;
  private final boolean valueIoSerializable;

  private AttachmentType(Function<Object, T> factory, @Nullable Codec<T> codec,
                         @Nullable StreamCodec<RegistryFriendlyByteBuf, T> syncCodec, boolean copyOnDeath,
                         boolean valueIoSerializable) {
    this.factory = factory;
    this.codec = codec;
    this.syncCodec = syncCodec;
    this.copyOnDeath = copyOnDeath;
    this.valueIoSerializable = valueIoSerializable;
  }

  public static <T> Builder<T> builder(Supplier<T> supplier) {
    return new Builder<>(holder -> supplier.get());
  }

  /** 可序列化附件：通过 {@link ValueIOSerializable} 的 ValueInput/ValueOutput 写入存档。 */
  public static <T extends ValueIOSerializable> Builder<T> serializable(Supplier<T> supplier) {
    Builder<T> builder = new Builder<>(holder -> supplier.get());
    builder.valueIoSerializable = true;
    return builder;
  }

  /** 可序列化附件：允许附件捕获持有者引用。 */
  public static <T extends ValueIOSerializable> Builder<T> serializable(Function<Object, T> factory) {
    Builder<T> builder = new Builder<>(factory);
    builder.valueIoSerializable = true;
    return builder;
  }

  public static <T> Builder<T> builder(Function<Object, T> factory) {
    return new Builder<>(factory);
  }

  public T create(Object holder) {
    return factory.apply(holder);
  }

  /** 该附件的持久化编解码器，未配置序列化时为 {@code null}。 */
  @Nullable
  public Codec<T> codec() {
    return codec;
  }

  /** 该附件的网络同步编解码器，未配置同步时为 {@code null}。 */
  @Nullable
  public StreamCodec<RegistryFriendlyByteBuf, T> syncCodec() {
    return syncCodec;
  }

  /** 是否在持有者死亡时复制到新持有者（例如玩家重生）。 */
  public boolean copyOnDeath() {
    return copyOnDeath;
  }

  /** 是否通过 {@link ValueIOSerializable} 进行持久化。 */
  public boolean isValueIoSerializable() {
    return valueIoSerializable;
  }

  public static class Builder<T> {
    private final Function<Object, T> factory;
    @Nullable
    private Codec<T> codec;
    @Nullable
    private StreamCodec<RegistryFriendlyByteBuf, T> syncCodec;
    private boolean copyOnDeath;
    private boolean valueIoSerializable;

    private Builder(Function<Object, T> factory) {
      this.factory = factory;
    }

    public Builder<T> serialize(Codec<T> codec) {
      this.codec = codec;
      return this;
    }

    public Builder<T> sync(StreamCodec<RegistryFriendlyByteBuf, T> syncCodec) {
      this.syncCodec = syncCodec;
      return this;
    }

    public Builder<T> copyOnDeath() {
      this.copyOnDeath = true;
      return this;
    }

    public AttachmentType<T> build() {
      return new AttachmentType<>(factory, codec, syncCodec, copyOnDeath, valueIoSerializable);
    }
  }
}
