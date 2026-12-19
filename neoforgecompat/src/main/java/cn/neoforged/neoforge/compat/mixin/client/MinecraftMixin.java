package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 客户端点击事件：右键空气（RightClickEmpty）与左键空气（LeftClickEmpty）。 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
  @Shadow
  public net.minecraft.client.player.LocalPlayer player;

  @Shadow
  public HitResult hitResult;

  /** startUseItem 中处理完实体/方块交互后、手持物品使用前的空手空气点击。 */
  @Inject(method = "startUseItem",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 1))
  private void neocompat$fireRightClickEmpty(CallbackInfo ci, @Local InteractionHand hand) {
    Minecraft self = (Minecraft) (Object) this;
    if (self.player == null) {
      return;
    }
    ItemStack held = self.player.getItemInHand(hand);
    if (held.isEmpty() && (self.hitResult == null || self.hitResult.getType() == HitResult.Type.MISS)) {
      CommonHooks.onEmptyClick(self.player, hand);
    }
  }

  /** startAttack 中未命中实体/方块时重置攻击冷却并触发左键空气事件。 */
  @Inject(method = "startAttack",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", shift = At.Shift.AFTER))
  private void neocompat$fireLeftClickEmpty(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
    Minecraft self = (Minecraft) (Object) this;
    if (self.player != null) {
      CommonHooks.onEmptyLeftClick(self.player);
    }
  }
}
