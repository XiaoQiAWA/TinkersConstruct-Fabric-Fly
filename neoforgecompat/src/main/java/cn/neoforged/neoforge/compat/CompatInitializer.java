package cn.neoforged.neoforge.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.event.AddServerReloadListenersEvent;
import cn.neoforged.neoforge.event.OnDatapackSyncEvent;
import cn.neoforged.neoforge.event.RegisterCommandsEvent;
import cn.neoforged.neoforge.event.TagsUpdatedEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 兼容层主入口：扫描 {@code @EventBusSubscriber} 并桥接 Fabric 回调。
 *
 * <p>注册相关事件不在这里广播：Fabric 会等到所有模组入口点执行完毕后才冻结原版注册表，
 * 因此 {@code RegisterEvent} 等事件由 {@link NeoForgeRegistrationBridge} 在冻结前统一处理。</p>
 */
public final class CompatInitializer implements ModInitializer {
  private static final Logger LOGGER = LogManager.getLogger("NeoForgeCompat/Reload");

  @Override
  public void onInitialize() {
    boolean client = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    EventBusSubscriberScanner.scan(client);
    NeoForgeRegistrationBridge.getOrCreateModBus();

    // Fabric 回调 -> NeoForge 事件
    CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
        NeoForgeRegistrationBridge.post(new RegisterCommandsEvent(dispatcher, selection, buildContext)));
    ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, manager, success) -> {
      if (success) {
        reloadDataListeners(server);
      }
    });
    // 首次数据包加载不会触发 END_DATA_PACK_RELOAD，服务器启动完成时补一次
    ServerLifecycleEvents.SERVER_STARTED.register(CompatInitializer::reloadDataListeners);
    ServerLifecycleEvents.SERVER_STARTING.register(server ->
        NeoForgeRegistrationBridge.post(new cn.neoforged.neoforge.event.server.ServerStartingEvent(server)));
    ServerLifecycleEvents.SERVER_STOPPING.register(server ->
        NeoForgeRegistrationBridge.post(new cn.neoforged.neoforge.event.server.ServerStoppingEvent(server)));
    ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
      NeoForgeRegistrationBridge.post(
          new cn.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(handler.getPlayer()));
      OnDatapackSyncEvent sync = new OnDatapackSyncEvent(server.getPlayerList(), handler.getPlayer());
      NeoForgeRegistrationBridge.post(sync);
      RecipeSync.send(server, sync);
    });
    ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
        NeoForgeRegistrationBridge.post(
            new cn.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(handler.getPlayer())));

    // 游戏内玩法事件桥接
    FabricEventBridge.register();
    // 创造模式标签页内容修改事件桥接
    CreativeTabBridge.register();
    // 配方实例同步（原版只同步配方展示数据）
    RecipeSync.registerClientbound();
    // 附件同步（类型在两侧注册，接收端由客户端入口注册）
    cn.neoforged.neoforge.network.registration.NetworkingCompat.registerClientboundType(
        cn.neoforged.neoforge.network.payload.SyncAttachmentPayload.TYPE,
        cn.neoforged.neoforge.network.payload.SyncAttachmentPayload.STREAM_CODEC);

    // 之后的注册事件时序由注册表冻结钩子接管
    NeoForgeRegistrationBridge.setModInitialized();
  }

  /** 数据包重载/启动完成后广播标签更新，并把模组请求的配方实例发送给客户端。 */
  private static void syncDatapack(MinecraftServer server) {
    NeoForgeRegistrationBridge.post(new TagsUpdatedEvent(server.registryAccess()));
    OnDatapackSyncEvent sync = new OnDatapackSyncEvent(server.getPlayerList(), null);
    NeoForgeRegistrationBridge.post(sync);
    RecipeSync.send(server, sync);
  }

  /**
   * 在数据包重载、标签绑定之后运行模组注册的数据重载监听器。
   *
   * <p>原版数据重载结束时标签才被绑定，而 NeoForge 的监听器需要能读取标签，
   * 因此这里等到重载完成后补跑一次，再广播标签更新事件。</p>
   */
  private static void reloadDataListeners(MinecraftServer server) {
    // 全局战利品修改器（GLM）数据重载：直接扫描 data/*/loot_modifiers/*.json
    cn.neoforged.neoforge.common.loot.LootModifierManager.reload(server.getResourceManager(), server.registryAccess());
    AddServerReloadListenersEvent event = new AddServerReloadListenersEvent(server.resources.managers());
    NeoForgeRegistrationBridge.post(event);
    Map<net.minecraft.resources.Identifier, PreparableReloadListener> listeners = event.getRegistry();
    if (listeners.isEmpty()) {
      syncDatapack(server);
      return;
    }
    PreparableReloadListener.SharedState state = new PreparableReloadListener.SharedState(server.getResourceManager());
    for (PreparableReloadListener listener : listeners.values()) {
      listener.prepareSharedState(state);
    }
    CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
    for (PreparableReloadListener listener : listeners.values()) {
      chain = chain.thenCompose(ignored -> listener.reload(state, Util.backgroundExecutor(),
        CompletableFuture::completedFuture, server));
    }
    chain.whenComplete((ignored, error) -> {
      if (error != null) {
        LOGGER.error("Failed to run mod reload listeners", error);
      }
      server.execute(() -> syncDatapack(server));
    });
  }
}
