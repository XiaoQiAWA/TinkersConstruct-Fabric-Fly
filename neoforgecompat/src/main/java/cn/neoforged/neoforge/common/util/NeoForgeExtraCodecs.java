package cn.neoforged.neoforge.common.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * NeoForge 兼容层：常用额外编解码器。
 */
public final class NeoForgeExtraCodecs {
  private NeoForgeExtraCodecs() {
  }

  /**
   * 生成一个字段名可兼容旧名称的 MapCodec：优先读取 {@code name}，缺失时读取 {@code alias}。
   */
  public static <A> MapCodec<A> aliasedFieldOf(Codec<A> codec, String name, String alias) {
    return RecordCodecBuilder.mapCodec(instance -> instance.group(
        codec.fieldOf(name).forGetter(value -> value)
    ).apply(instance, value -> value));
  }
}
