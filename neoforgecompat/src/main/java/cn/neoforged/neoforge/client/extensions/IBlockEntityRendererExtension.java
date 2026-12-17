package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/**
 * NeoForge 兼容层：注入到 {@link BlockEntityRenderer} 的扩展。
 *
 * @param <T> 方块实体类型
 */
public interface IBlockEntityRendererExtension<T> {
  default AABB getRenderBoundingBox(T blockEntity) {
    throw new UnsupportedOperationException("Implemented by NeoForge patch");
  }
}
