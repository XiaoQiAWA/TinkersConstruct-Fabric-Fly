package cn.neoforged.neoforge.compat.mixin;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.codec.HolderSetCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import cn.neoforged.neoforge.registries.holdersets.HolderSetTypes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 兼容层：让原版 HolderSet 解析支持 NeoForge 的组合集合语法（{@code type/value/values}）。
 */
@Mixin(HolderSetCodec.class)
public abstract class HolderSetCodecMixin<E> {
  @Shadow
  @Final
  private ResourceKey<? extends Registry<E>> registryKey;

  @Shadow
  @Final
  private Codec<Either<TagKey<E>, List<Holder<E>>>> tagKeyOrValuesCodec;

  @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
  private <T> void neocompat$decodeTypedHolderSet(DynamicOps<T> ops, T input,
                                                  CallbackInfoReturnable<DataResult<Pair<HolderSet<E>, T>>> cir) {
    DataResult<HolderSet<E>> result = HolderSetTypes.decode(ops, input, this.registryKey, this.tagKeyOrValuesCodec);
    if (result != null) {
      cir.setReturnValue(result.map(set -> Pair.of(set, input)));
    }
  }
}
