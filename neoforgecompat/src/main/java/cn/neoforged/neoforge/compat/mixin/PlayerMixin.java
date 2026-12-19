package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

/** 玩家相关兼容层事件钩子：tick、攻击、挖掘速度、弹药查询。 */
@Mixin(Player.class)
public abstract class PlayerMixin {
  @WrapMethod(method = "tick()V")
  private void neocompat$firePlayerTick(Operation<Void> original) {
    Player self = (Player) (Object) this;
    EventHooks.firePlayerTickPre(self);
    original.call();
    EventHooks.firePlayerTickPost(self);
  }

  /** 攻击实体前广播可取消的 {@code AttackEntityEvent}（可触发胸甲无武器攻击等修饰器）。 */
  @WrapMethod(method = "attack(Lnet/minecraft/world/entity/Entity;)V")
  private void neocompat$fireAttackEntity(Entity target, Operation<Void> original) {
    Player self = (Player) (Object) this;
    AttackEntityEvent event = new AttackEntityEvent(self, target);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      return;
    }
    original.call(target);
  }

  /** 挖掘速度计算后广播 {@code PlayerEvent.BreakSpeed}，允许工具修饰器修改挖掘速度。 */
  @WrapMethod(method = "getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F")
  private float neocompat$fireBreakSpeed(BlockState state, Operation<Float> original) {
    Player self = (Player) (Object) this;
    float speed = original.call(state);
    PlayerEvent.BreakSpeed event = new PlayerEvent.BreakSpeed(self, state, speed, null);
    NeoForgeRegistrationBridge.post(event);
    return event.isCanceled() ? 0.0F : event.getNewSpeed();
  }

  /** 弹药查询时广播 {@code LivingGetProjectileEvent}。 */
  @WrapMethod(method = "getProjectile(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;")
  private ItemStack neocompat$getProjectile(ItemStack heldWeapon, Operation<ItemStack> original) {
    Player self = (Player) (Object) this;
    ItemStack ammo = original.call(heldWeapon);
    return CommonHooks.getProjectile(self, heldWeapon, ammo);
  }
}
