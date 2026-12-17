package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import cn.neoforged.neoforge.common.SoundAction;
import cn.neoforged.neoforge.fluids.FluidStack;

/**
 * 兼容层：注入到 {@link Fluid} 的 NeoForge 扩展。
 *
 * <p>通过 {@code loom:injected_interfaces} 注入，使依赖模组可以直接调用
 * {@code fluid.getLightEmission()} 等 NeoForge API。</p>
 */
public interface IFluidExtension {
  /** 液体发光等级。 */
  default int getLightEmission() {
    FluidState state = ((Fluid) this).defaultFluidState();
    if (state == null || state.isEmpty()) {
      return 0;
    }
    return state.createLegacyBlock().getLightEmission();
  }

  /** 该流体在给定堆叠下的桶物品。 */
  default ItemStack getBucket(FluidStack stack) {
    return new ItemStack(BuiltInRegistries.ITEM.getValueOrThrow(((Fluid) this).getBucket()));
  }

  /** 该流体是否会淹死生物。 */
  default boolean canDrownIn(net.minecraft.world.entity.LivingEntity entity) {
    return true;
  }

  /** 自定义流体移动逻辑；返回 false 表示使用原版逻辑。 */
  default boolean move(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.phys.Vec3 movementVector,
                       double gravity) {
    return false;
  }

  /** 该流体的默认描述键。 */
  default String getDescriptionId() {
    Fluid self = (Fluid) this;
    // 原版液体沿用方块名称，避免直接暴露 fluid.minecraft.* 这类没有翻译的键
    if (self == Fluids.WATER) {
      return "block.minecraft.water";
    }
    if (self == Fluids.LAVA) {
      return "block.minecraft.lava";
    }
    return net.minecraft.util.Util.makeDescriptionId("fluid", BuiltInRegistries.FLUID.getKey(self));
  }

  /** 该流体的显示名称，默认借用桶物品的名称。 */
  default net.minecraft.network.chat.Component getDescription() {
    net.minecraft.world.item.Item bucket = BuiltInRegistries.ITEM.getValueOrThrow(((Fluid) this).getBucket());
    return net.minecraft.network.chat.Component.translatable(bucket.getDescriptionId());
  }

  /** 该流体在给定堆叠下的描述键。 */
  default String getDescriptionId(FluidStack stack) {
    return getDescriptionId();
  }

  /** 该流体执行给定动作时的音效；移植层没有扩展流体属性，因此默认没有音效。 */
  default SoundEvent getSound(SoundAction action) {
    return null;
  }

  /** 该流体在给定位置被放置时使用的流体状态，默认使用默认流体状态。 */
  default FluidState getStateForPlacement(BlockAndLightGetter getter, BlockPos pos, FluidStack stack) {
    return ((Fluid) this).defaultFluidState();
  }

  /** 该流体在给定位置放置时是否会被蒸发（例如下界中的水），默认不蒸发。 */
  default boolean isVaporizedOnPlacement(Level level, BlockPos pos, FluidStack stack) {
    return false;
  }

  /** 流体被蒸发时的表现，默认不执行任何操作。 */
  default void onVaporize(net.minecraft.world.entity.LivingEntity entity, Level level, BlockPos pos, FluidStack stack) {
  }
}
