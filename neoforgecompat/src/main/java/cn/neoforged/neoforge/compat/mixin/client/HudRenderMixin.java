package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import cn.neoforged.neoforge.client.gui.VanillaGuiLayers;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 把 NeoForge 的 {@code RenderGuiLayerEvent} 桥接到原版 HUD 的各个绘制方法。
 *
 * <p>原版 HUD 没有命名图层，这里按方法对应到 {@link VanillaGuiLayers} 的标识符：
 * 绘制前触发 {@code Pre}（可取消以跳过该层），绘制后触发 {@code Post}。</p>
 */
@Mixin(Hud.class)
public abstract class HudRenderMixin {
  @Unique
  private static boolean neocompat$pre(GuiGraphicsExtractor graphics, Identifier name) {
    RenderGuiLayerEvent.Pre event = new RenderGuiLayerEvent.Pre(graphics, name);
    NeoForgeRegistrationBridge.post(event);
    return event.isCanceled();
  }

  @Unique
  private static void neocompat$post(GuiGraphicsExtractor graphics, Identifier name) {
    NeoForgeRegistrationBridge.post(new RenderGuiLayerEvent.Post(graphics, name));
  }

  @Inject(method = "extractCameraOverlays", at = @At("HEAD"), cancellable = true)
  private void neocompat$cameraOverlaysPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.CAMERA_OVERLAYS)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractCameraOverlays", at = @At("TAIL"))
  private void neocompat$cameraOverlaysPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.CAMERA_OVERLAYS);
  }

  @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
  private void neocompat$crosshairPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.CROSSHAIR)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractCrosshair", at = @At("TAIL"))
  private void neocompat$crosshairPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.CROSSHAIR);
  }

  @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
  private void neocompat$effectsPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.EFFECTS)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractEffects", at = @At("TAIL"))
  private void neocompat$effectsPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.EFFECTS);
  }

  @Inject(method = "extractBossOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$bossOverlayPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.BOSS_OVERLAY)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractBossOverlay", at = @At("TAIL"))
  private void neocompat$bossOverlayPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.BOSS_OVERLAY);
  }

  @Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
  private void neocompat$hotbarPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.HOTBAR)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractItemHotbar", at = @At("TAIL"))
  private void neocompat$hotbarPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.HOTBAR);
  }

  @Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
  private void neocompat$selectedItemNamePre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.SELECTED_ITEM_NAME)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractSelectedItemName", at = @At("TAIL"))
  private void neocompat$selectedItemNamePost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.SELECTED_ITEM_NAME);
  }

  @Inject(method = "extractVehicleHealth", at = @At("HEAD"), cancellable = true)
  private void neocompat$vehicleHealthPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.VEHICLE_HEALTH)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractVehicleHealth", at = @At("TAIL"))
  private void neocompat$vehicleHealthPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.VEHICLE_HEALTH);
  }

  /**
   * 26.4 的 HUD 血条由原版布局直接绘制，Mantle 的 NeoForge 版自定义心形渲染器在这里
   * 会取消原版图层却画不出内容（表现为生存模式没有血条），因此不广播该图层的 Pre 事件，
   * 交给原版渲染；Post 仍然广播，避免影响其他监听器。
   */
  @Inject(method = "extractHearts", at = @At("TAIL"))
  private void neocompat$playerHealthPost(GuiGraphicsExtractor graphics, Player player, int xLeft, int yLineBase,
                                          int healthRowHeight, int heartOffsetIndex, float maxHealth, int currentHealth,
                                          int oldHealth, int totalAbsorption, boolean blink, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.PLAYER_HEALTH);
  }

  @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
  private static void neocompat$armorPre(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows,
                                         int healthRowHeight, int xLeft, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.ARMOR_LEVEL)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractArmor", at = @At("TAIL"))
  private static void neocompat$armorPost(GuiGraphicsExtractor graphics, Player player, int yLineBase, int numHealthRows,
                                          int healthRowHeight, int xLeft, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.ARMOR_LEVEL);
  }

  @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
  private void neocompat$foodPre(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.FOOD_LEVEL)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractFood", at = @At("TAIL"))
  private void neocompat$foodPost(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.FOOD_LEVEL);
  }

  @Inject(method = "extractAirBubbles", at = @At("HEAD"), cancellable = true)
  private void neocompat$airPre(GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.AIR_LEVEL)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractAirBubbles", at = @At("TAIL"))
  private void neocompat$airPost(GuiGraphicsExtractor graphics, Player player, int vehicleHearts, int yLineAir, int xRight, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.AIR_LEVEL);
  }

  @Inject(method = "extractOverlayMessage", at = @At("HEAD"), cancellable = true)
  private void neocompat$overlayMessagePre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.OVERLAY_MESSAGE)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractOverlayMessage", at = @At("TAIL"))
  private void neocompat$overlayMessagePost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.OVERLAY_MESSAGE);
  }

  @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
  private void neocompat$titlePre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.TITLE)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractTitle", at = @At("TAIL"))
  private void neocompat$titlePost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.TITLE);
  }

  @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
  private void neocompat$chatPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.CHAT)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractChat", at = @At("TAIL"))
  private void neocompat$chatPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.CHAT);
  }

  @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
  private void neocompat$scoreboardPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.SCOREBOARD_SIDEBAR)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractScoreboardSidebar", at = @At("TAIL"))
  private void neocompat$scoreboardPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.SCOREBOARD_SIDEBAR);
  }

  @Inject(method = "extractSleepOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$sleepPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.SLEEP_OVERLAY)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractSleepOverlay", at = @At("TAIL"))
  private void neocompat$sleepPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.SLEEP_OVERLAY);
  }

  @Inject(method = "extractDemoOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$demoPre(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.DEMO_OVERLAY)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractDemoOverlay", at = @At("TAIL"))
  private void neocompat$demoPost(GuiGraphicsExtractor graphics, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.DEMO_OVERLAY);
  }

  @Inject(method = "extractSubtitleOverlay", at = @At("HEAD"), cancellable = true)
  private void neocompat$subtitlePre(GuiGraphicsExtractor graphics, boolean deferRendering, CallbackInfo ci) {
    if (neocompat$pre(graphics, VanillaGuiLayers.SUBTITLE_OVERLAY)) {
      ci.cancel();
    }
  }

  @Inject(method = "extractSubtitleOverlay", at = @At("TAIL"))
  private void neocompat$subtitlePost(GuiGraphicsExtractor graphics, boolean deferRendering, CallbackInfo ci) {
    neocompat$post(graphics, VanillaGuiLayers.SUBTITLE_OVERLAY);
  }

  /** 经验等级是在 {@code extractHotbarAndDecorations} 里静态调用的，用重定向包住它。 */
  @Redirect(
      method = "extractHotbarAndDecorations",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"))
  private static void neocompat$experienceLevel(GuiGraphicsExtractor graphics, Font font, int level) {
    boolean canceled = neocompat$pre(graphics, VanillaGuiLayers.EXPERIENCE_LEVEL);
    if (!canceled) {
      ContextualBar.extractExperienceLevel(graphics, font, level);
    }
    neocompat$post(graphics, VanillaGuiLayers.EXPERIENCE_LEVEL);
  }
}


