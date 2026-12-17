package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 兼容层：把 NeoForge 的 {@code Item#onLeftClickEntity} 接回原版攻击流程。
 *
 * <p>NeoForge 补丁会在 {@code Player#attack} 里先交给手持物品处理，物品返回 {@code true}
 * 时跳过原版伤害结算。匠魂的近战工具正是通过这个入口执行
 * {@code ToolAttackUtil#attackEntity}（吸血、流血、冰冻、熔炼等近战效果全在这里），
 * 缺少这一步会导致绝大多数工具效果失效。</p>
 */
@Mixin(Player.class)
public abstract class PlayerAttackMixin {
  @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
  private void neocompat$onLeftClickEntity(Entity target, CallbackInfo ci) {
    Player self = (Player) (Object) this;
    // 与原版 / NeoForge 的攻击前置条件保持一致
    if (self.isSpectator() || !target.isAttackable() || target.skipAttackInteraction(self)) {
      return;
    }
    ItemStack stack = self.getMainHandItem();
    if (!stack.isEmpty() && stack.getItem() instanceof IItemExtension extension
      && extension.onLeftClickEntity(stack, self, target)) {
      ci.cancel();
    }
  }
}
