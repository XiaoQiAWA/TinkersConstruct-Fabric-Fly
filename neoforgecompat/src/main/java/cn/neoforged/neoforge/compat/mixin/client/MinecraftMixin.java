package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import cn.neoforged.neoforge.client.event.InputEvent;
import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.compat.ClientInputCompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 客户端点击事件：InputEvent.InteractionKeyMappingTriggered、右键空气（RightClickEmpty）与左键空气（LeftClickEmpty）。 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
  @Shadow
  public LocalPlayer player;

  @Shadow
  public HitResult hitResult;

  @Shadow
  @Final
  public Options options;

  @Shadow
  public MultiPlayerGameMode gameMode;

  @Shadow
  public ClientLevel level;

  @Shadow
  protected int missTime;

  /** 当前点击输入事件，供同一轮的手部挥动/发包逻辑读取 shouldSwingHand。 */
  @Unique
  private InputEvent.InteractionKeyMappingTriggered neocompat$clickInputEvent;

  /** continueAttack：左键持续攻击方块前广播 InputEvent.InteractionKeyMappingTriggered。 */
  @WrapMethod(method = "continueAttack")
  private void neocompat$continueAttack(boolean down, Operation<Void> original) {
    if (!down) {
      this.missTime = 0;
    }

    if (this.missTime <= 0 && !this.player.isUsingItem()) {
      ItemStack heldItem = this.player.getItemInHand(InteractionHand.MAIN_HAND);
      if (!heldItem.has(DataComponents.PIERCING_WEAPON)) {
        SwingAnimation swingAnimation = heldItem.getAttackAnimation();
        if (down && this.hitResult != null && this.hitResult.getType() == HitResult.Type.BLOCK) {
          BlockHitResult blockHit = (BlockHitResult) this.hitResult;
          BlockPos pos = blockHit.getBlockPos();
          if (!this.level.getBlockState(pos).isAir()) {
            Direction direction = blockHit.getDirection();
            InputEvent.InteractionKeyMappingTriggered inputEvent =
              ClientInputCompat.onClickInput(0, this.options.keyAttack, InteractionHand.MAIN_HAND);
            if ((inputEvent.isCanceled() || this.gameMode.continueDestroyBlock(pos, direction))
                && inputEvent.shouldSwingHand()) {
              this.player.swing(InteractionHand.MAIN_HAND, swingAnimation, false);
              this.player.connection.send(ServerboundPunchPacket.INSTANCE);
            }
          }
        } else {
          this.gameMode.stopDestroyBlock();
        }
      }
    }
  }

  /** startAttack：左键攻击前广播 InputEvent.InteractionKeyMappingTriggered。 */
  @Inject(method = "startAttack",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getAttackAnimation()Lnet/minecraft/world/item/component/SwingAnimation;"),
    cancellable = true)
  private void neocompat$fireAttackClickInput(CallbackInfoReturnable<Boolean> cir, @Local ItemStack heldItem) {
    InputEvent.InteractionKeyMappingTriggered event =
      ClientInputCompat.onClickInput(0, this.options.keyAttack, InteractionHand.MAIN_HAND);
    this.neocompat$clickInputEvent = event;
    if (event.isCanceled()) {
      if (event.shouldSwingHand()) {
        this.player.swing(InteractionHand.MAIN_HAND, heldItem.getAttackAnimation(), false);
      }
      cir.setReturnValue(false);
    }
  }

  @WrapOperation(method = "startAttack",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;piercingAttack(Lnet/minecraft/world/item/component/SwingAnimation;Lnet/minecraft/world/item/component/PiercingWeapon;)V"))
  private void neocompat$wrapPiercingAttack(MultiPlayerGameMode gameMode, SwingAnimation animation,
                                            PiercingWeapon weapon, Operation<Void> original) {
    if (this.neocompat$clickInputEvent == null || this.neocompat$clickInputEvent.shouldSwingHand()) {
      original.call(gameMode, animation, weapon);
    }
  }

  @WrapOperation(method = "startAttack",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"))
  private boolean neocompat$wrapAttackSwing(LocalPlayer player, InteractionHand hand, SwingAnimation animation,
                                            boolean send, Operation<Boolean> original) {
    if (this.neocompat$clickInputEvent != null && !this.neocompat$clickInputEvent.shouldSwingHand()) {
      return false;
    }
    return original.call(player, hand, animation, send);
  }

  @WrapOperation(method = "startAttack",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
  private void neocompat$wrapAttackPunch(ClientPacketListener connection, Packet<?> packet, Operation<Void> original) {
    if (this.neocompat$clickInputEvent == null || this.neocompat$clickInputEvent.shouldSwingHand()) {
      original.call(connection, packet);
    }
  }

  /** startUseItem：右键使用前广播 InputEvent.InteractionKeyMappingTriggered（每只手各一次）。 */
  @Inject(method = "startUseItem",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getInteractAnimation()Lnet/minecraft/world/item/component/SwingAnimation;"),
    cancellable = true)
  private void neocompat$fireUseClickInput(CallbackInfo ci, @Local InteractionHand hand, @Local ItemStack heldItem) {
    InputEvent.InteractionKeyMappingTriggered event =
      ClientInputCompat.onClickInput(1, this.options.keyUse, hand);
    this.neocompat$clickInputEvent = event;
    if (event.isCanceled()) {
      if (event.shouldSwingHand()) {
        this.player.swing(hand, heldItem.getInteractAnimation(), false);
      }
      ci.cancel();
    }
  }

  @WrapOperation(method = "startUseItem",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z"))
  private boolean neocompat$wrapUseSwing(LocalPlayer player, InteractionHand hand, SwingAnimation animation,
                                         boolean send, Operation<Boolean> original) {
    if (this.neocompat$clickInputEvent != null && !this.neocompat$clickInputEvent.shouldSwingHand()) {
      return false;
    }
    return original.call(player, hand, animation, send);
  }

  /** pickBlockOrEntity：中键选取前广播 InputEvent.InteractionKeyMappingTriggered。 */
  @Inject(method = "pickBlockOrEntity", at = @At("HEAD"), cancellable = true)
  private void neocompat$firePickBlockClickInput(CallbackInfo ci) {
    if (this.hitResult != null && this.hitResult.getType() != HitResult.Type.MISS) {
      InputEvent.InteractionKeyMappingTriggered event =
        ClientInputCompat.onClickInput(2, this.options.keyPickItem, InteractionHand.MAIN_HAND);
      if (event.isCanceled()) {
        ci.cancel();
      }
    }
  }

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
  private void neocompat$fireLeftClickEmpty(CallbackInfoReturnable<Boolean> cir) {
    Minecraft self = (Minecraft) (Object) this;
    if (self.player != null) {
      CommonHooks.onEmptyLeftClick(self.player);
    }
  }
}
