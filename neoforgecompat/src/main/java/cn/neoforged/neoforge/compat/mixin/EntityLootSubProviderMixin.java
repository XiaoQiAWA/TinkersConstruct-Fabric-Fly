package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.extensions.IEntityLootSubProviderExtension;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** 复刻 NeoForge 补丁：实体战利品表校验只覆盖模组自己的实体。 */
@Mixin(EntityLootSubProvider.class)
public abstract class EntityLootSubProviderMixin implements IEntityLootSubProviderExtension {
  @Shadow
  @Final
  private FeatureFlagSet allowed;
  @Shadow
  @Final
  private FeatureFlagSet required;
  @Shadow
  @Final
  private Map<EntityType<?>, Map<ResourceKey<LootTable>, LootTable.Builder>> map;
  @Shadow
  protected LootTableSubProvider.Context output;

  @Shadow
  public abstract void generate();

  @Inject(method = "run", at = @At("HEAD"), cancellable = true)
  private void neocompat$runKnownEntities(CallbackInfo callback) {
    generate();
    Set<ResourceKey<LootTable>> seen = new HashSet<>();
    for (EntityType<?> entityType : getKnownEntityTypes().toList()) {
      if (!entityType.isEnabled(allowed)) {
        continue;
      }
      Optional<ResourceKey<LootTable>> defaultTable = entityType.getDefaultLootTable();
      Map<ResourceKey<LootTable>, LootTable.Builder> tables = map.remove(entityType);
      if (defaultTable.isPresent()) {
        if (entityType.isEnabled(required) && (tables == null || !tables.containsKey(defaultTable.get()))) {
          throw new IllegalStateException(String.format(Locale.ROOT, "Missing loottable '%s' for '%s'",
            defaultTable.get(), BuiltInRegistries.ENTITY_TYPE.getKey(entityType)));
        }
        if (tables != null) {
          tables.forEach((key, builder) -> {
            if (!seen.add(key)) {
              throw new IllegalStateException(String.format(Locale.ROOT, "Duplicate loottable '%s' for '%s'",
                key, BuiltInRegistries.ENTITY_TYPE.getKey(entityType)));
            }
            output.accept(key, builder);
          });
        }
      } else if (tables != null) {
        throw new IllegalStateException(String.format(Locale.ROOT,
          "Weird loottables '%s' for '%s', not a LivingEntity so should not have loot",
          tables.keySet(), BuiltInRegistries.ENTITY_TYPE.getKey(entityType)));
      }
    }
    if (!map.isEmpty()) {
      throw new IllegalStateException("Unimplemented loot tables: " + map.keySet());
    }
    callback.cancel();
  }
}
