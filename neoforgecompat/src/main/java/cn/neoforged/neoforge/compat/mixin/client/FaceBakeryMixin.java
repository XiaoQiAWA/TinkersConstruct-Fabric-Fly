package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.math.Quadrant;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;
import cn.neoforged.neoforge.client.model.ExtraFaceData;
import cn.neoforged.neoforge.client.model.FaceDataStore;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 兼容层：把 {@link ExtraFaceData} 的颜色与发光等级写入烘焙后的面片。
 *
 * <p>26.4 原版的 {@link CuboidFace} 不携带额外面数据，兼容层把数据存在旁表里；
 * 这里在烘焙每个面时读取旁表并调整发光等级、记录顶点颜色供渲染器使用。</p>
 */
@Mixin(FaceBakery.class)
public abstract class FaceBakeryMixin {
  @WrapMethod(
    method = "bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace;Lnet/minecraft/client/resources/model/sprite/Material$Baked;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;Lnet/minecraft/core/Direction;I)Lnet/minecraft/client/resources/model/geometry/BakedQuad;")
  private static BakedQuad neocompat$bakeQuadWithFaceData(ModelBaker baker, Vector3fc from, Vector3fc to,
                                                          CuboidFace face, Material.Baked material,
                                                          Direction facing, ModelState modelState,
                                                          CuboidRotation rotation, Direction shadeDirectionOverride,
                                                          int lightEmission, Operation<BakedQuad> original) {
    ExtraFaceData data = FaceDataStore.faceData(face);
    int emission = Math.max(lightEmission, data.lightEmission());
    BakedQuad quad = original.call(baker, from, to, face, material, facing, modelState, rotation,
      shadeDirectionOverride, emission);
    if (data.color() != FaceDataStore.WHITE && data.color() != -1) {
      FaceDataStore.applyQuadColor(quad, data.color());
    }
    return quad;
  }
}
