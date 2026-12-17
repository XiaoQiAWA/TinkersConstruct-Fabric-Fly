package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.conditions.ConditionalResourceSupport;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.StrictJsonParser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.Reader;

/**
 * 兼容层：数据包注册表条目加载时求值 {@code neoforge:conditions}。
 *
 * <p>条件不满足的条目返回跳过标记，由 {@link RegistryLoadTaskMixin} 从注册流程中过滤掉。</p>
 */
@Mixin(RegistryLoadTask.PendingRegistration.class)
public class PendingRegistrationMixin {
  /** 给编解码器提供条件上下文（例如读取 {@code ConditionalOps.retrieveContext()} 的代码）。 */
  @ModifyVariable(method = "loadFromResource", at = @At("HEAD"), argsOnly = true, index = 1)
  private static RegistryOps<JsonElement> neocompat$wrapOps(RegistryOps<JsonElement> ops) {
    return ConditionalResourceSupport.wrap(ops);
  }

  @Inject(method = "loadFromResource", at = @At("HEAD"), cancellable = true)
  private static void neocompat$skipConditional(Decoder<?> decoder, RegistryOps<JsonElement> ops, ResourceKey<?> key,
                                                Resource resource, CallbackInfoReturnable<Either<?, Exception>> callback) {
    if (ops.compressMaps()) {
      return;
    }
    try (Reader reader = resource.openAsReader()) {
      JsonElement json = StrictJsonParser.parse(reader);
      if (ConditionalResourceSupport.shouldSkip(ops, json)) {
        callback.setReturnValue(Either.right(ConditionalResourceSupport.SKIPPED));
      }
    } catch (Exception ignored) {
      // 解析失败交给原版处理，保留原始报错信息
    }
  }
}
