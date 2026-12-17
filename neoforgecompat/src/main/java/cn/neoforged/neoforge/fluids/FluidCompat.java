package cn.neoforged.neoforge.fluids;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/** 兼容层：液体的原版等价查询。 */
public final class FluidCompat {
  private FluidCompat() {
  }

  /**
   * 液体发光等级。
   *
   * <p>NeoForge 在 {@link Fluid} 上扩展了该方法，原版可通过液体对应的方块状态推导。</p>
   */
  public static int lightEmission(Fluid fluid) {
    FluidState state = fluid.defaultFluidState();
    if (state == null || state.isEmpty()) {
      return 0;
    }
    return state.createLegacyBlock().getLightEmission();
  }
}
