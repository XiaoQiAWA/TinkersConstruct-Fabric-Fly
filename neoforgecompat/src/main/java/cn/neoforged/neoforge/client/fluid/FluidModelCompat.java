package cn.neoforged.neoforge.client.fluid;

import net.minecraft.client.renderer.block.FluidModel;

import javax.annotation.Nullable;

/** 兼容层：从原版液体模型读取 NeoForge 风格的着色来源。 */
public final class FluidModelCompat {
  private FluidModelCompat() {
  }

  @Nullable
  public static FluidTintSource tintSource(@Nullable FluidModel model) {
    return model != null && model.tintSource() instanceof FluidTintSource tint ? tint : null;
  }
}
