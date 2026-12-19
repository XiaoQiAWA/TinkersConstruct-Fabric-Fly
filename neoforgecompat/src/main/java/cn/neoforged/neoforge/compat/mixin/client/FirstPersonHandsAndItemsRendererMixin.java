package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.client.event.RenderHandEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;

/** 渲染第一人称手持物品前广播可取消的 {@code RenderHandEvent}。 */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
  @WrapMethod(
    method = "submitArmWithItem(Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V")
  private void neocompat$fireRenderHand(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state,
                                        float partialTicks, float xRot, InteractionHand hand, float attack,
                                        ItemStack stack, float inverseArmHeight, PoseStack poseStack,
                                        SubmitNodeCollector collector, int lightCoords, Operation<Void> original) {
    RenderHandEvent event = new RenderHandEvent(hand, poseStack, collector, playerState, partialTicks, xRot, attack,
      inverseArmHeight, stack);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      return;
    }
    original.call(playerState, state, partialTicks, xRot, hand, attack, stack, inverseArmHeight, poseStack, collector, lightCoords);
  }
}
