package cn.neoforged.neoforge.common.world;

/**
 * NeoForge 兼容层：生物群系可变信息。
 *
 * <p>兼容层不参与原版生物群系构建流程，这里只提供修改器需要的构建器外壳。</p>
 */
public final class ModifiableBiomeInfo {
  private ModifiableBiomeInfo() {
  }

  public static final class BiomeInfo {
    private BiomeInfo() {
    }

    public static final class Builder {
      private final BiomeGenerationSettingsBuilder generationSettings = new BiomeGenerationSettingsBuilder();
      private final MobSpawnSettingsBuilder mobSpawnSettings = new MobSpawnSettingsBuilder();

      public BiomeGenerationSettingsBuilder getGenerationSettings() {
        return generationSettings;
      }

      public MobSpawnSettingsBuilder getMobSpawnSettings() {
        return mobSpawnSettings;
      }
    }
  }
}
