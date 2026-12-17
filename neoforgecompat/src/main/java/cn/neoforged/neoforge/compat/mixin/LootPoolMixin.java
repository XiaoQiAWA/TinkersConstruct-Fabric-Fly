package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import cn.neoforged.neoforge.common.extensions.ILootPoolExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

/** 运行期允许替换战利品池条目，以支持战利品注入。 */
@Mixin(LootPool.class)
public abstract class LootPoolMixin implements ILootPoolExtension {
  @Shadow
  @Final
  @Mutable
  private List<LootPoolEntryContainer> entries;

  @Override
  public void setEntries(List<LootPoolEntryContainer> entries) {
    this.entries = entries;
  }
}
