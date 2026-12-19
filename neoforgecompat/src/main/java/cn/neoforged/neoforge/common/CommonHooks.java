package cn.neoforged.neoforge.common;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import cn.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import cn.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：原版行为钩子。 */
public final class CommonHooks {
  private CommonHooks() {
  }

  /**
   * 投掷物品。兼容层没有 {@code ItemTossEvent}，因此直接走原版丢弃逻辑。
   */
  @Nullable
  public static ItemEntity onPlayerTossEvent(Player player, ItemStack item, boolean thrownFromHand, Prediction prediction) {
    return player.drop(item, thrownFromHand, prediction);
  }

  public static boolean onPlayerAttackTarget(Player player, Entity target) {
    return true;
  }

  /** 右键方块：构造并广播 {@code PlayerInteractEvent.RightClickBlock}。 */
  public static cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock onRightClickBlock(
      Player player, net.minecraft.world.InteractionHand hand, net.minecraft.core.BlockPos pos,
      net.minecraft.world.phys.BlockHitResult hitResult) {
    var event = new cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(player, hand, pos, hitResult);
    cn.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 广播暴击事件，返回可修改的事件实例。 */
  public static CriticalHitEvent fireCriticalHit(Player player, Entity target, boolean critical, float damageMultiplier) {
    CriticalHitEvent event = new CriticalHitEvent(player, target, damageMultiplier, critical);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 广播横扫事件。 */
  public static SweepAttackEvent fireSweepAttack(Player player, Entity target, boolean sweeping) {
    SweepAttackEvent event = new SweepAttackEvent(player, target, sweeping);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 当前正在合成站等 GUI 中操作的玩家，供原版配方逻辑读取。 */
  private static final ThreadLocal<Player> CRAFTING_PLAYER = new ThreadLocal<>();

  public static void setCraftingPlayer(@Nullable Player player) {
    if (player == null) {
      CRAFTING_PLAYER.remove();
    } else {
      CRAFTING_PLAYER.set(player);
    }
  }

  @Nullable
  public static Player getCraftingPlayer() {
    return CRAFTING_PLAYER.get();
  }

  /** 查询活体实体的弹药，并广播 {@code LivingGetProjectileEvent}。 */
  public static ItemStack getProjectile(net.minecraft.world.entity.LivingEntity living,
                                        ItemStack projectileWeapon, ItemStack ammo) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent(living, projectileWeapon, ammo);
    cn.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
    return event.getProjectileItemStack();
  }

  /** 玩家破坏方块的实际移除逻辑，等价于 NeoForge 的 {@code BlockState#onDestroyedByPlayer}。 */
  public static boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                            ItemStack toolStack, boolean willHarvest) {
    FluidState fluid = level.getFluidState(pos);
    if (level.isClientSide()) {
      // 客户端按 MultiPlayerGameMode#destroyBlock 的方式写回液体方块
      return level.setBlock(pos, fluid.createLegacyBlock(), 11);
    }
    // 服务端按 ServerPlayerGameMode#destroyBlock 的方式直接移除
    return level.removeBlock(pos, false);
  }

  /** 是否可以把状态效果施加到生物上：先广播 {@code MobEffectEvent.Applicable}，再回退到原版判定。 */
  public static boolean canMobEffectBeApplied(net.minecraft.world.entity.LivingEntity living,
                                              net.minecraft.world.effect.MobEffectInstance effect,
                                              @Nullable Entity source) {
    var event = new cn.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable(living, effect, source);
    NeoForge.EVENT_BUS.post(event);
    return event.getApplicationResult();
  }

  /** 伤害流程：护甲/附魔减伤后广播 {@code LivingDamageEvent.Pre}，返回可修改的最终伤害。 */
  public static float onLivingDamagePre(net.minecraft.world.entity.LivingEntity entity,
                                        cn.neoforged.neoforge.common.damagesource.DamageContainer container) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre(entity, container)).getNewDamage();
  }

  /** 伤害流程：生命值结算后广播 {@code LivingDamageEvent.Post}。 */
  public static void onLivingDamagePost(net.minecraft.world.entity.LivingEntity entity,
                                        cn.neoforged.neoforge.common.damagesource.DamageContainer container) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post(entity, container));
  }

  /** 生物起跳时广播 {@code LivingEvent.LivingJumpEvent}。 */
  public static void onLivingJump(net.minecraft.world.entity.LivingEntity entity) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent(entity));
  }

  /** 实体可见度倍率：广播 {@code LivingVisibilityEvent} 并返回钳制后的最终倍率。 */
  public static double getEntityVisibilityMultiplier(net.minecraft.world.entity.LivingEntity entity,
                                                     @Nullable Entity lookingEntity, double visibilityMultiplier) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent(entity, lookingEntity, visibilityMultiplier);
    NeoForge.EVENT_BUS.post(event);
    return Math.clamp(event.getVisibilityModifier(), 0.0D, 10.0D);
  }

  /** 生物落地事件，允许参与者改写坠落距离与伤害倍率。 */
  public static cn.neoforged.neoforge.event.entity.living.LivingFallEvent onLivingFall(
      net.minecraft.world.entity.LivingEntity entity, double distance, float damageMultiplier) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingFallEvent(entity, distance, damageMultiplier);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 玩家破坏方块前的可取消事件。 */
  public static cn.neoforged.neoforge.event.level.BlockEvent.BreakEvent fireBlockBreak(
      Level level, net.minecraft.world.level.GameType gameType, Player player, BlockPos pos, BlockState state) {
    var event = new cn.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, player);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 右键空气点击（主副手各触发一次 RightClickEmpty）。 */
  public static void onEmptyClick(Player player, net.minecraft.world.InteractionHand hand) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickEmpty(player, hand));
  }

  /** 左键空气点击。 */
  public static void onEmptyLeftClick(Player player) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty(player));
  }

  /** 玩家击杀实体的战利品事件由 {@link cn.neoforged.neoforge.event.EventHooks} 处理，这里保持空实现占位。 */
  public static void onPlayerDestroyItem(Player player, ItemStack stack, net.minecraft.world.InteractionHand hand) {
    cn.neoforged.neoforge.event.EventHooks.onPlayerDestroyItem(player, stack, hand);
  }
}
