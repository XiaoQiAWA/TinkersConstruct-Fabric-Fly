package cn.neoforged.neoforge.client.extensions.common;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.client.resources.model.EquipmentClientInfo;

import javax.annotation.Nullable;

/**
 * NeoForge 兼容层：物品的客户端扩展。
 *
 * <p>按物品查询已注册的扩展，未注册时回退到默认实现。</p>
 */
public interface IClientItemExtensions {
  IClientItemExtensions DEFAULT = new IClientItemExtensions() {
  };

  static IClientItemExtensions of(ItemStack stack) {
    return ClientExtensionsManager.item(stack.getItem());
  }

  /** 返回物品使用的字体，{@code null} 表示使用原版字体。 */
  @Nullable
  default Font getFont(ItemStack stack, FontContext context) {
    return null;
  }

  /** 手臂持物时使用的姿态，{@code null} 表示使用原版行为。 */
  @Nullable
  default HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
    return null;
  }

  /** 第一人称手持物变换；返回 {@code true} 表示跳过原版变换。 */
  default boolean applyForgeHandTransform(PoseStack poseStack, PlayerRenderState playerRenderState, HumanoidArm arm,
                                          ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
    return false;
  }

  /** 盔甲层的染色，返回 0 表示跳过该层渲染。 */
  default int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
    return fallbackColor;
  }

  /** 盔甲层默认染色（传入 {@link #getArmorLayerTintColor} 的 fallbackColor）。 */
  default int getDefaultDyeColor(ItemStack stack) {
    return DyedItemColor.getOrDefault(stack, 0);
  }

  /** 盔甲层贴图，{@code null} 表示使用原版贴图。 */
  @Nullable
  default net.minecraft.resources.Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
                                                            EquipmentClientInfo.Layer layer,
                                                            net.minecraft.resources.Identifier fallback) {
    return null;
  }

  /** 字体使用场景。 */
  enum FontContext {
    TOOLTIP,
    GUI
  }
}
