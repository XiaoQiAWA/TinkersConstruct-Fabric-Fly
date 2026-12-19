package cn.neoforged.neoforge.fluids;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * NeoForge 兼容层：牛奶流体。
 *
 * <p>仅用于数据生成与配方展示；不作为可放置流体使用。</p>
 */
public final class MilkFluid extends BaseFlowingFluid {
  public MilkFluid() {
    super(Fluid.Properties.of().bucketItem(Items.MILK_BUCKET.builtInRegistryHolder().key()), null);
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    return Blocks.WATER.defaultBlockState();
  }

  @Override
  public boolean isSource(FluidState state) {
    return true;
  }
}
