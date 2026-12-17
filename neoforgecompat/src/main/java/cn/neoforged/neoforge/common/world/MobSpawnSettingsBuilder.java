package cn.neoforged.neoforge.common.world;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.MobSpawnSettings;

/** NeoForge 兼容层：生物生成设置构建器。 */
public final class MobSpawnSettingsBuilder {
  private final MobSpawnSettings.Builder delegate = new MobSpawnSettings.Builder();

  public MobSpawnSettingsBuilder addSpawn(EntityType<?> type, int weight, IntProvider count) {
    delegate.addSpawn(type, type.getCategory(), weight, count);
    return this;
  }

  public MobSpawnSettingsBuilder addSpawn(EntityType<?> type, int weight, int minCount, int maxCount) {
    delegate.addSpawn(type, weight, minCount, maxCount);
    return this;
  }

  public MobSpawnSettings.Builder vanilla() {
    return delegate;
  }
}
