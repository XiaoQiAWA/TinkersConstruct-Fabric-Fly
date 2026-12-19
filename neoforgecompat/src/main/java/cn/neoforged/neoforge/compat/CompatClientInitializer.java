package cn.neoforged.neoforge.compat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import cn.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import cn.neoforged.neoforge.client.SkullModelCompat;
import cn.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import cn.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import cn.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import cn.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import cn.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import cn.neoforged.neoforge.registries.DeferredRegister;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import cn.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

/**
 * 兼容层客户端入口：桥接客户端专用的 NeoForge 注册与生命周期事件。
 *
 * <p>这些事件既不能早于所有模组入口点（监听器尚未注册），也不能晚于客户端资源加载，
 * 因此由 {@link NeoForgeRegistrationBridge} 在注册表冻结前统一触发。</p>
 */
public final class CompatClientInitializer implements ClientModInitializer {
  private static final List<ResourceKey<? extends Registry<?>>> CLIENT_CUSTOM_KEYS = List.of(
    NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE,
    NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_DISPATCHER_TYPE
  );
  private static boolean clientSetupDone;

  @Override
  public void onInitializeClient() {
    // 客户端命令：把 NeoForge 的客户端命令注册事件桥接到 Fabric
    ClientCommandBridge.register();
    // 附件同步接收端
    net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
        cn.neoforged.neoforge.network.payload.SyncAttachmentPayload.TYPE,
        (payload, context) -> AttachmentSyncClient.handle(payload));
    ClientPlayConnectionEvents.DISCONNECT.register((listener, client) ->
      NeoForgeRegistrationBridge.post(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, client.player, listener.getConnection())));
    // 物品提示：把 Fabric 回调转发为 ItemTooltipEvent（工具修饰器提示依赖此事件）
    net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
      var minecraft = net.minecraft.client.Minecraft.getInstance();
      var display = stack.getOrDefault(net.minecraft.core.component.DataComponents.TOOLTIP_DISPLAY,
        net.minecraft.world.item.component.TooltipDisplay.DEFAULT);
      NeoForgeRegistrationBridge.post(new cn.neoforged.neoforge.event.entity.player.ItemTooltipEvent(
        stack, minecraft == null ? null : minecraft.player, lines, flag, context, display));
    });
    NeoForgeRegistrationBridge.addClientSetupHook(CompatClientInitializer::onClientSetup);
  }

  /** 客户端注册表构建完成、尚未冻结时调用：广播客户端注册事件与客户端生命周期事件。 */
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void onClientSetup() {
    if (clientSetupDone) {
      return;
    }
    clientSetupDone = true;

    // 客户端专用注册表（此时尚未冻结）
    Registry<? extends Registry<?>> clientRoot = (Registry) BuiltInClientRegistries.BUILDER.registry;
    DeferredRegister.flushAll(clientRoot);
    NeoForgeRegistrationBridge.postRegisterEvents(clientRoot);
    for (ResourceKey<? extends Registry<?>> key : CLIENT_CUSTOM_KEYS) {
      NeoForgeRegistrationBridge.post(new RegisterEvent(key));
    }

    // 客户端生命周期事件
    NeoForgeRegistrationBridge.post(new FMLClientSetupEvent());
    // 实体模型层与头颅模型必须在 EntityModelSet 构建前注册
    NeoForgeRegistrationBridge.post(new EntityRenderersEvent.RegisterLayerDefinitions());
    NeoForgeRegistrationBridge.post(new EntityRenderersEvent.CreateSkullModels(
        SkullModelCompat.models(), SkullBlockRenderer.SKIN_BY_TYPE));
    AddClientReloadListenersEvent reloadListeners = new AddClientReloadListenersEvent();
    NeoForgeRegistrationBridge.post(reloadListeners);
    reloadListeners.getRegistry().forEach((id, listener) ->
      ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id, listener));
    NeoForgeRegistrationBridge.post(new RegisterClientExtensionsEvent());
    // 收集模组自定义渲染管线，随后由 RenderPipelines 预编译钩子追加
    RenderPipelineManagerCompat.init();
  }
}
