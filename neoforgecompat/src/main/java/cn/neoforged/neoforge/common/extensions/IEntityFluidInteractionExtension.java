package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;

/** 兼容层：注入到 {@link EntityFluidInteraction} 的 NeoForge 扩展。 */
public interface IEntityFluidInteractionExtension {
  /** 指定流体在实体包围盒上的高度。 */
  default double getFluidHeight(Fluid fluid) {
    for (EntityFluidInteraction.Tracker tracker : ((EntityFluidInteraction) this).fluidTrackers) {
      if (tracker.fluidType.value() == fluid) {
        return tracker.height;
      }
    }
    return 0D;
  }

  /** 实体是否处于指定流体中。 */
  default boolean isInFluid(Fluid fluid) {
    return getFluidHeight(fluid) > 0D;
  }

  /** 实体包围盒上最高的流体。 */
  default Fluid getMaxHeightFluid() {
    double height = 0D;
    Holder<Fluid> maxType = null;
    for (EntityFluidInteraction.Tracker tracker : ((EntityFluidInteraction) this).fluidTrackers) {
      if (tracker.height > height) {
        height = tracker.height;
        maxType = tracker.fluidType;
      }
    }
    return maxType == null ? net.minecraft.world.level.material.Fluids.EMPTY : maxType.value();
  }
}
