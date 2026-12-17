package cn.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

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

  private AttachmentType(Function<Object, T> factory, @Nullable Codec<T> codec,
                         @Nullable StreamCodec<RegistryFriendlyByteBuf, T> syncCodec, boolean copyOnDeath) {
    this.factory = factory;
    this.codec = codec;
    this.syncCodec = syncCodec;
    this.copyOnDeath = copyOnDeath;
  }

  public static <T> Builder<T> builder(Supplier<T> supplier) {
    return new Builder<>(holder -> supplier.get());
  }

  /** 兼容层：可序列化附件（序列化编解码器需另行通过 {@link Builder#serialize} 指定）。 */
  public static <T> Builder<T> serializable(Supplier<T> supplier) {
    return new Builder<>(holder -> supplier.get());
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

  public static class Builder<T> {
    private final Function<Object, T> factory;
    @Nullable
    private Codec<T> codec;
    @Nullable
    private StreamCodec<RegistryFriendlyByteBuf, T> syncCodec;
    private boolean copyOnDeath;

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
      return new AttachmentType<>(factory, codec, syncCodec, copyOnDeath);
    }
  }
}
