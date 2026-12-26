package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import cn.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容层：服务端实体加入世界时广播 {@code EntityJoinLevelEvent}。
 *
 * <p>NeoForge 在 {@code PersistentEntitySectionManager#addEntity} 开头触发事件并允许取消；
 * 所有服务端实体（包括玩家）都会经过这里。</p>
 */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
  @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
  private void neocompat$fireEntityJoinLevel(EntityAccess entity, boolean loaded,
                                              CallbackInfoReturnable<Boolean> cir) {
    if (entity instanceof Entity actual) {
      EntityJoinLevelEvent event = new EntityJoinLevelEvent(actual, actual.level(), loaded);
      NeoForgeRegistrationBridge.post(event);
      if (event.isCanceled()) {
        cir.setReturnValue(false);
      }
    }
  }
}
