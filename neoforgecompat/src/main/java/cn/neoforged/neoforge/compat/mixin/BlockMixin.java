package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.neoforge.event.level.BlockDropsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 把 NeoForge 的 {@code BlockDropsEvent} 桥接到原版方块掉落流程。
 *
 * <p>新版原版没有 {@code getExpDrop}，方块经验由其 {@code spawnAfterBreak} 自行通过
 * {@code popExperience} 产出。因此这里在 {@code dropResources} 期间捕获物品与经验，
 * 流程结束后统一触发事件，再按事件结果放回世界。</p>
 */
@Mixin(Block.class)
public abstract class BlockMixin implements cn.neoforged.neoforge.common.extensions.IBlockExtension {
  @Unique
  private static boolean neocompat$capturing = false;
  @Unique
  private static List<ItemEntity> neocompat$capturedDrops = null;
  @Unique
  private static int neocompat$capturedExperience = 0;

  /** 进入掉落收集；非服务端或已处于收集状态时不动。 */
  @Inject(
      method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
      at = @At("HEAD"))
  private static void neocompat$beginCapture(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity,
                                             @Nullable Entity breaker, ItemStack tool, CallbackInfo ci) {
    if (level instanceof ServerLevel && !neocompat$capturing) {
      neocompat$capturing = true;
      neocompat$capturedDrops = new ArrayList<>();
      neocompat$capturedExperience = 0;
    }
  }

  /** 收集物品：拦截 {@code popResource} 中把掉落物加入世界的一步。 */
  @Redirect(
      method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
  private static boolean neocompat$captureBlockDrop(Level level, Entity entity) {
    if (neocompat$capturing && neocompat$capturedDrops != null) {
      neocompat$capturedDrops.add((ItemEntity) entity);
      return true;
    }
    return level.addFreshEntity(entity);
  }

  /** 收集经验：处于收集状态时先记录，不立即产出。 */
  @Inject(
      method = "popExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;I)V",
      at = @At("HEAD"),
      cancellable = true)
  private void neocompat$captureBlockExperience(ServerLevel level, BlockPos pos, int amount, CallbackInfo ci) {
    if (neocompat$capturing) {
      neocompat$capturedExperience += amount;
      ci.cancel();
    }
  }

  /** 收集结束：触发事件并按结果放回世界。 */
  @Inject(
      method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
      at = @At("RETURN"))
  private static void neocompat$finishCapture(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity,
                                              @Nullable Entity breaker, ItemStack tool, CallbackInfo ci) {
    if (!(level instanceof ServerLevel serverLevel) || !neocompat$capturing) {
      return;
    }
    List<ItemEntity> drops = neocompat$capturedDrops;
    int experience = neocompat$capturedExperience;
    neocompat$capturing = false;
    neocompat$capturedDrops = null;
    neocompat$capturedExperience = 0;
    if (drops == null) {
      return;
    }
    BlockDropsEvent event = new BlockDropsEvent(serverLevel, pos, state, blockEntity, drops, breaker, tool, experience);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      return;
    }
    for (ItemEntity entity : event.getDrops()) {
      serverLevel.addFreshEntity(entity);
    }
    if (event.getDroppedExperience() > 0 && serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)) {
      ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), event.getDroppedExperience());
    }
  }
}
