package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.conditions.ConditionalResourceSupport;
import cn.neoforged.neoforge.common.extensions.ILootTableExtension;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.stream.Stream;

/** 兼容层：把因条件不满足而跳过标记的注册表条目从注册流程中过滤掉，并记录战利品表 ID。 */
@Mixin(RegistryLoadTask.class)
public abstract class RegistryLoadTaskMixin {
  @SuppressWarnings("rawtypes")
  @ModifyVariable(method = "registerElements", at = @At("HEAD"), argsOnly = true)
  private Stream neocompat$filterSkipped(Stream elements) {
    return elements.filter(element -> {
      RegistryLoadTask.PendingRegistration registration = (RegistryLoadTask.PendingRegistration) element;
      if (ConditionalResourceSupport.isSkipped(registration.value())) {
        return false;
      }
      registration.value().ifLeft(value -> {
        if (value instanceof LootTable table && registration.key().registry().equals(Registries.LOOT_TABLE)) {
          ((ILootTableExtension) table).setLootTableId(registration.key().identifier());
        }
      });
      return true;
    });
  }
}
