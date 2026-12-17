package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.FluidModel;
import cn.neoforged.neoforge.client.fluid.FluidTintSource;
import cn.neoforged.neoforge.client.fluid.FluidTintSources;

import javax.annotation.Nullable;

/** 兼容层：注入到 {@link FluidModel} 的 NeoForge 扩展。 */
public interface IFluidModelExtension {
  /** 液体着色来源，未注册时为 {@code null}。 */
  @Nullable
  default FluidTintSource fluidTintSource() {
    BlockTintSource source = ((FluidModel) this).tintSource();
    // 原版水使用普通 BlockTintSource，NeoForge 侧统一包装成 FluidTintSource 才能取到颜色
    return source == null ? null : FluidTintSources.of(source);
  }
}
