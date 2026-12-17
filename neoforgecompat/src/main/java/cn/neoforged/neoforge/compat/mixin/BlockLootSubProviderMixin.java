package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.extensions.IBlockLootSubProviderExtension;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.Block;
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
import java.util.Set;

/** 复刻 NeoForge 补丁：方块战利品表校验只覆盖模组自己的方块。 */
@Mixin(BlockLootSubProvider.class)
public abstract class BlockLootSubProviderMixin implements IBlockLootSubProviderExtension {
  @Shadow
  @Final
  private Map<ResourceKey<LootTable>, LootTable.Builder> map;
  @Shadow
  @Final
  private FeatureFlagSet enabledFeatures;
  @Shadow
  protected LootTableSubProvider.Context output;

  @Shadow
  public abstract void generate();

  @Inject(method = "run", at = @At("HEAD"), cancellable = true)
  private void neocompat$runKnownBlocks(CallbackInfo callback) {
    generate();
    Set<ResourceKey<LootTable>> seen = new HashSet<>();
    for (Block block : getKnownBlocks()) {
      if (!block.isEnabled(enabledFeatures)) {
        continue;
      }
      block.getLootTable().ifPresent(key -> {
        if (!seen.add(key)) {
          return;
        }
        LootTable.Builder builder = map.remove(key);
        if (builder == null) {
          throw new IllegalStateException(String.format(Locale.ROOT,
            "Missing loottable '%s' for '%s'", key.identifier(), BuiltInRegistries.BLOCK.getKey(block)));
        }
        output.accept(key, builder);
      });
    }
    if (!map.isEmpty()) {
      throw new IllegalStateException("Unimplemented loot tables: " + map.keySet());
    }
    callback.cancel();
  }
}
