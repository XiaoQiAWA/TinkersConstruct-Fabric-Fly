package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.conditions.ConditionalResourceSupport;
import net.minecraft.resources.RegistryLoadTask;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.stream.Stream;

/** 兼容层：把因条件不满足而跳过标记的注册表条目从注册流程中过滤掉。 */
@Mixin(RegistryLoadTask.class)
public abstract class RegistryLoadTaskMixin {
  @SuppressWarnings("rawtypes")
  @ModifyVariable(method = "registerElements", at = @At("HEAD"), argsOnly = true)
  private Stream neocompat$filterSkipped(Stream elements) {
    return elements.filter(element -> {
      RegistryLoadTask.PendingRegistration registration = (RegistryLoadTask.PendingRegistration) element;
      return !ConditionalResourceSupport.isSkipped(registration.value());
    });
  }
}
