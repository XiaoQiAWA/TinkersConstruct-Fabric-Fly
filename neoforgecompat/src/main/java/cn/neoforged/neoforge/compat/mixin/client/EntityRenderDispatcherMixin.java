package cn.neoforged.neoforge.compat.mixin.client;

import cn.neoforged.neoforge.client.event.EntityRenderersEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.function.Supplier;

/** 原版重建实体渲染器后广播 {@code EntityRenderersEvent.AddLayers}，让模组能追加渲染层。 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
  @Shadow
  private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;
  @Shadow
  private Map<PlayerModelType, AvatarRenderer<AbstractClientPlayer>> playerRenderers;
  @Shadow
  private Map<PlayerModelType, AvatarRenderer<ClientMannequin>> mannequinRenderers;
  @Shadow
  @Final
  private Supplier<EntityModelSet> entityModels;

  @Inject(method = "onResourceManagerReload", at = @At("RETURN"))
  private void neocompat$addLayers(CallbackInfo callback) {
    NeoForgeRegistrationBridge.post(new EntityRenderersEvent.AddLayers(
      this.renderers, this.playerRenderers, this.mannequinRenderers, null, this.entityModels.get()));
  }
}
