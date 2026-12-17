package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.crafting.IngredientCodecs;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * 兼容层：把 NeoForge 的自定义配料接入原版 {@link Ingredient} 的编解码器。
 *
 * <p>NeoForge 是在补丁里直接把 {@code Ingredient.CODEC} 换成
 * {@code IngredientCodecs.codec(原版)}；这里在静态初始化结束时做同样的替换，
 * 这样所有读取该字段的配方（包括嵌套在 {@code neoforge:compound} 里的子配料）
 * 都能识别 {@code neoforge:ingredient_type}。</p>
 */
@Mixin(Ingredient.class)
public class IngredientMixin {
  @Shadow
  @Final
  @Mutable
  private static Codec<Ingredient> CODEC;
  @Shadow
  @Final
  @Mutable
  private static StreamCodec<RegistryFriendlyByteBuf, Ingredient> CONTENTS_STREAM_CODEC;
  @Shadow
  @Final
  @Mutable
  private static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> OPTIONAL_CONTENTS_STREAM_CODEC;

  @Inject(method = "<clinit>", at = @At("TAIL"))
  private static void neocompat$replaceCodecs(CallbackInfo callback) {
    CODEC = IngredientCodecs.codec(CODEC);
    CONTENTS_STREAM_CODEC = IngredientCodecs.streamCodec(CONTENTS_STREAM_CODEC);
    OPTIONAL_CONTENTS_STREAM_CODEC = IngredientCodecs.optionalStreamCodec(OPTIONAL_CONTENTS_STREAM_CODEC);
  }
}
