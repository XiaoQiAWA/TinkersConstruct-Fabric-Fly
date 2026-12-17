package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import cn.neoforged.neoforge.common.ItemAbilities;
import cn.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

/**
 * 兼容层：把 NeoForge 的 {@code Block#getToolModifiedState} 接回原版工具使用流程。
 *
 * <p>新版原版用数据组件 {@code minecraft:block_transformer} 驱动斧/铲/锄的方块变换，
 * 只会命中注册表里内置的转换表，不会询问方块自身。NeoForge 则在工具使用时按
 * {@code AXE_STRIP/AXE_SCRAPE/AXE_WAX_OFF/SHOVEL_FLATTEN/HOE_TILL} 依次调用方块的
 * {@code getToolModifiedState}。这里在数据驱动转换的最前面补上同样的询问，
 * 使匠魂自定义方块（可剥皮原木、氧化平台、打蜡平台等）能被原版工具正确变换。</p>
 */
@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {
  /** Mantle 侧注入到方块的工具改造入口（兼容层不能直接依赖 mantle，故反射获取一次）。 */
  @Nullable
  private static Method neocompat$toolModifiedStateMethod;
  private static boolean neocompat$toolModifiedStateResolved;

  @Inject(method = "transformBlock", at = @At("HEAD"), cancellable = true)
  private void neocompat$customToolModifiedState(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
    // 与 transformBlock 内部的 playerHasBlockingItemUseIntent 判定保持一致
    Player player = context.getPlayer();
    if (player != null && context.getHand() == InteractionHand.MAIN_HAND
      && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive()) {
      return;
    }
    ItemStack stack = context.getItemInHand();
    Holder<BlockTransformer> holder = stack.get(DataComponents.BLOCK_TRANSFORMER);
    if (holder == null) {
      return;
    }
    ResourceKey<BlockTransformer> key = holder.unwrapKey().orElse(null);
    if (key == null) {
      return;
    }
    ItemAbility[] actions;
    if (key.equals(BlockTransformers.AXE)) {
      actions = new ItemAbility[]{ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF};
    } else if (key.equals(BlockTransformers.SHOVEL)) {
      actions = new ItemAbility[]{ItemAbilities.SHOVEL_FLATTEN};
    } else if (key.equals(BlockTransformers.HOE)) {
      actions = new ItemAbility[]{ItemAbilities.HOE_TILL};
    } else {
      return;
    }
    Level level = context.getLevel();
    BlockPos pos = context.getClickedPos();
    BlockState state = level.getBlockState(pos);
    Method method = neocompat$toolModifiedState();
    if (method == null) {
      return;
    }
    for (ItemAbility action : actions) {
      BlockState modified = neocompat$invokeToolModifiedState(method, state.getBlock(), state, context, action);
      if (modified != null) {
        neocompat$applyTransform(level, pos, context, state, modified, action, player, stack);
        cir.setReturnValue(InteractionResult.SUCCESS);
        return;
      }
    }
  }

  @Nullable
  private static Method neocompat$toolModifiedState() {
    if (!neocompat$toolModifiedStateResolved) {
      neocompat$toolModifiedStateResolved = true;
      try {
        Class<?> extension = Class.forName("slimeknights.mantle.fabric.extensions.IBlockExtension");
        neocompat$toolModifiedStateMethod = extension.getMethod("getToolModifiedState", BlockState.class,
          UseOnContext.class, ItemAbility.class, boolean.class);
      } catch (ReflectiveOperationException ignored) {
        neocompat$toolModifiedStateMethod = null;
      }
    }
    return neocompat$toolModifiedStateMethod;
  }

  @Nullable
  private static BlockState neocompat$invokeToolModifiedState(Method method, Block block, BlockState state,
                                                              UseOnContext context, ItemAbility action) {
    try {
      return (BlockState) method.invoke(block, state, context, action, false);
    } catch (ReflectiveOperationException | RuntimeException ignored) {
      return null;
    }
  }

  /** 按 NeoForge 工具物品的行为应用变换：成就、音效、粒子、方块更新与耐久消耗。 */
  private static void neocompat$applyTransform(Level level, BlockPos pos, UseOnContext context, BlockState original,
                                               BlockState modified, ItemAbility action, @Nullable Player player,
                                               ItemStack stack) {
    if (player instanceof ServerPlayer serverPlayer) {
      CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
    }
    SoundEvent sound = switch (action.name()) {
      case "axe_strip" -> SoundEvents.AXE_STRIP.value();
      case "axe_scrape" -> SoundEvents.AXE_SCRAPE.value();
      case "axe_wax_off" -> SoundEvents.AXE_WAX_OFF.value();
      case "shovel_flatten" -> SoundEvents.SHOVEL_FLATTEN.value();
      case "hoe_till" -> SoundEvents.HOE_TILL.value();
      default -> null;
    };
    if (sound != null) {
      level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, modified));
    level.levelEvent(player, LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(original));
    if (!level.isClientSide()) {
      level.setBlock(pos, modified, Block.UPDATE_ALL_IMMEDIATE);
    }
    if (player != null) {
      stack.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
    }
  }
}
