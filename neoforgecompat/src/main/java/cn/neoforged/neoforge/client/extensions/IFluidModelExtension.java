package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.renderer.block.FluidModel;
import cn.neoforged.neoforge.client.fluid.FluidTintSource;

import javax.annotation.Nullable;

/** 兼容层：注入到 {@link FluidModel} 的 NeoForge 扩展。 */
public interface IFluidModelExtension {
  /** 液体着色来源，未注册时为 {@code null}。 */
  @Nullable
  default FluidTintSource fluidTintSource() {
    return ((FluidModel) this).tintSource() instanceof FluidTintSource tint ? tint : null;
  }
}
