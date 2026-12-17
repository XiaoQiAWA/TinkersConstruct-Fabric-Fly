package cn.neoforged.neoforge.compat.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * 兼容层：为 {@link FireBlock} 补上 NeoForge 的 {@code setFlammable}。
 */
@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
  @Shadow
  private Object2IntMap<Block> igniteOdds;

  @Shadow
  private Object2IntMap<Block> burnOdds;

  public void setFlammable(Block block, int igniteOdds, int burnOdds) {
    this.igniteOdds.put(block, igniteOdds);
    this.burnOdds.put(block, burnOdds);
  }
}
