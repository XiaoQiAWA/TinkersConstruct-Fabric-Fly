package cn.neoforged.neoforge.compat;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.storage.loot.LootTable;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.event.LootTableLoadEvent;
import cn.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/**
 * 兼容层的 Fabric → NeoForge 游戏事件桥接。
 *
 * <p>NeoForge 的许多玩法事件依赖对原版的补丁，Fabric 上改用对应的 Fabric API 回调或 Mixin。
 * 这里集中处理能用 Fabric API 直接表达的那部分事件。</p>
 */
public final class FabricEventBridge {
  private FabricEventBridge() {
  }

  /** 注册所有可基于 Fabric API 完成的桥接。 */
  public static void register() {
    registerLootTableEvents();
    registerPlayerEvents();
    registerEntityLeaveLevel();
    registerInteractionEvents();
  }

  /** 所有战利品表加载完成后逐个触发 {@code LootTableLoadEvent}（对应 NeoForge 在解码期的时机）。 */
  private static void registerLootTableEvents() {
    LootTableEvents.ALL_LOADED.register((resourceManager, lootRegistry) -> {
      for (LootTable table : lootRegistry) {
        Identifier id = lootRegistry.getKey(table);
        if (id != null) {
          NeoForgeRegistrationBridge.post(new LootTableLoadEvent(id, table));
        }
      }
    });
  }

  /** 玩家重生时复制数据，映射为 {@code PlayerEvent.Clone}，并复制附件。 */
  private static void registerPlayerEvents() {
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
      NeoForgeRegistrationBridge.post(new PlayerEvent.Clone(newPlayer, oldPlayer, !alive));
      ((IEntityExtension) newPlayer).copyAttachmentsFrom(oldPlayer, !alive);
    });
    // 重生完成后触发 PlayerRespawnEvent（末地返回时 alive=true 表示未经过死亡）
    ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
      NeoForgeRegistrationBridge.post(new PlayerEvent.PlayerRespawnEvent(newPlayer, alive)));
  }

  /** 实体卸载或跨维度切换时触发 {@code EntityLeaveLevelEvent}。 */
  private static void registerEntityLeaveLevel() {
    ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) ->
        NeoForgeRegistrationBridge.post(new EntityLeaveLevelEvent(entity, level)));
    ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
      NeoForgeRegistrationBridge.post(new EntityLeaveLevelEvent(player, origin));
      NeoForgeRegistrationBridge.post(new PlayerEvent.PlayerChangedDimensionEvent(
          player, origin.dimension(), destination.dimension()));
    });
    ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL.register((original, newEntity, origin, destination) ->
        NeoForgeRegistrationBridge.post(new EntityLeaveLevelEvent(original, origin)));
  }

  /** 右键方块映射为 {@code PlayerInteractEvent.RightClickBlock}。 */
  private static void registerInteractionEvents() {
    UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
      PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(
          player, hand, hitResult.getBlockPos(), hitResult);
      NeoForgeRegistrationBridge.post(event);
      // 与 NeoForge 一致：取消时返回事件指定的 cancellationResult（默认 PASS，继续后续交互）。
      return event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
    });
    // 左键方块：Post Action.START（记录命中面、胸甲工具交互）
    AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
      PlayerInteractEvent.LeftClickBlock event = new PlayerInteractEvent.LeftClickBlock(
          player, pos, direction, PlayerInteractEvent.LeftClickBlock.Action.START);
      NeoForgeRegistrationBridge.post(event);
      if (event.isCanceled() || event.getUseBlock() == net.minecraft.util.TriState.FALSE) {
        return InteractionResult.FAIL;
      }
      return InteractionResult.PASS;
    });
    // 右键实体：Post EntityInteract（胸甲/工具右键实体）
    UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
      PlayerInteractEvent.EntityInteract event = new PlayerInteractEvent.EntityInteract(
          player, hand, entity, hitResult.getLocation());
      NeoForgeRegistrationBridge.post(event);
      return event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
    });
  }
}
