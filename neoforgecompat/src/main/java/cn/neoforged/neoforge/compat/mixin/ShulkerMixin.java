package cn.neoforged.neoforge.compat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 兼容层：潜影贝随机传送时广播 {@code EntityTeleportEvent.EnderEntity}。 */
@Mixin(Shulker.class)
public abstract class ShulkerMixin {
  @Shadow
  protected SynchedEntityData entityData;

  @Shadow
  @Final
  protected static final EntityDataAccessor<Byte> DATA_PEEK_ID = null;

  @Invoker("findAttachableSurface")
  protected abstract Direction neocompat$findAttachableSurface(BlockPos target);

  @Invoker("setAttachFace")
  protected abstract void neocompat$setAttachFace(Direction direction);

  @WrapMethod(method = "teleportSomewhere")
  private boolean neocompat$teleportSomewhereWithEvent(Operation<Boolean> original) {
    Shulker self = (Shulker) (Object) this;
    if (!self.isNoAi() && self.isAlive()) {
      BlockPos oldPos = self.blockPosition();
      Level level = self.level();
      for (int attempt = 0; attempt < 5; attempt++) {
        BlockPos target = oldPos.offset(
            Mth.randomBetweenInclusive(self.getRandom(), -8, 8),
            Mth.randomBetweenInclusive(self.getRandom(), -8, 8),
            Mth.randomBetweenInclusive(self.getRandom(), -8, 8));
        if (target.getY() > level.getMinY()
            && level.isEmptyBlock(target)
            && level.getWorldBorder().isWithinBounds(target)
            && level.noCollision(self, new net.minecraft.world.phys.AABB(target).deflate(1.0E-6))) {
          Direction attachmentDirection = neocompat$findAttachableSurface(target);
          if (attachmentDirection != null) {
            EntityTeleportEvent.EnderEntity event =
                EventHooks.onEnderTeleport(self, target.getX(), target.getY(), target.getZ());
            if (event.isCanceled()) {
              attachmentDirection = null;
            }
            target = BlockPos.containing(event.getTargetX(), event.getTargetY(), event.getTargetZ());
          }
          if (attachmentDirection != null
              && !level.getBlockState(target.relative(attachmentDirection)).is(BlockTags.SHULKER_DOES_NOT_TELEPORT_TO)) {
            self.unRide();
            neocompat$setAttachFace(attachmentDirection);
            self.playSound(SoundEvents.SHULKER_TELEPORT);
            self.setPos(target.getX() + 0.5, target.getY(), target.getZ() + 0.5);
            level.gameEvent(GameEvent.TELEPORT, oldPos, GameEvent.Context.of(self));
            int packedDiff = BlockUtil.packDifferenceInPosition(oldPos, self.blockPosition(), 8, 8, 8);
            level.levelEvent(2016, oldPos, packedDiff);
            this.entityData.set(DATA_PEEK_ID, (byte) 0);
            self.setTarget(null);
            return true;
          }
        }
      }
      return false;
    }
    return false;
  }
}
