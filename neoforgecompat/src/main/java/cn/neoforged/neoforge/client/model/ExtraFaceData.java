package cn.neoforged.neoforge.client.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * NeoForge 兼容层：注入到模型面片上的额外数据。
 *
 * @param color            颜色（ARGB）
 * @param lightEmission    发光等级 0-15
 * @param ambientOcclusion 是否启用环境光遮蔽
 */
public record ExtraFaceData(int color, int lightEmission, boolean ambientOcclusion) {
  public static final ExtraFaceData DEFAULT = new ExtraFaceData(0xFFFFFFFF, 0, true);

  public static final Codec<Integer> COLOR = Codec.either(Codec.INT, Codec.STRING).xmap(
      either -> either.map(Function.identity(), str -> (int) Long.parseLong(str, 16)),
      color -> Either.right(Integer.toHexString(color)));

  public static final Codec<ExtraFaceData> CODEC = RecordCodecBuilder.create(builder -> builder.group(
      COLOR.optionalFieldOf("color", 0xFFFFFFFF).forGetter(ExtraFaceData::color),
      Codec.intRange(0, 15).optionalFieldOf("light_emission", 0).forGetter(ExtraFaceData::lightEmission),
      Codec.BOOL.optionalFieldOf("ambient_occlusion", true).forGetter(ExtraFaceData::ambientOcclusion)
  ).apply(builder, ExtraFaceData::new));

  @Nullable
  public static ExtraFaceData read(@Nullable JsonElement obj, @Nullable ExtraFaceData fallback) throws JsonParseException {
    if (obj == null) {
      return fallback;
    }
    return CODEC.parse(JsonOps.INSTANCE, obj).getOrThrow(JsonParseException::new);
  }
}
