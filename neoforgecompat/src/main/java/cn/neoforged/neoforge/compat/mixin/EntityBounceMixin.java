package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容层：实体落地弹跳系数改为询问方块扩展。
 *
 * <p>原版只读方块属性里的固定系数，NeoForge 提供带位置的
 * {@code getBounceRestitution(level, pos, state, entity)}，匠魂的凝固黏液块、黏钢块
 * 用它按实体定制弹跳。</p>
 */
@Mixin(Entity.class)
public abstract class EntityBounceMixin {
  @Inject(method = "getBlockBounciness", at = @At("RETURN"), cancellable = true)
  private void neocompat$getBounceRestitution(Block block, CallbackInfoReturnable<Double> cir) {
    Entity self = (Entity) (Object) this;
    Level level = self.level();
    if (level == null) {
      return;
    }
    BlockPos pos = self.getBlockPosBelowThatAffectsMyMovement();
    BlockState state = level.getBlockState(pos);
    if (state.getBlock() != block) {
      return;
    }
    float restitution = ((IBlockExtension) block).getBounceRestitution(level, pos, state, self);
    cir.setReturnValue((double) (self instanceof LivingEntity ? restitution : restitution * 0.8F));
  }
}
