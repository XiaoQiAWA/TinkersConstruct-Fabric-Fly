package cn.neoforged.neoforge.compat;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import cn.neoforged.neoforge.common.extensions.IRecipeManagerExtension;
import cn.neoforged.neoforge.event.OnDatapackSyncEvent;
import cn.neoforged.neoforge.network.PacketDistributor;
import cn.neoforged.neoforge.network.handling.IPayloadContext;
import cn.neoforged.neoforge.network.payload.RecipeContentPayload;
import cn.neoforged.neoforge.network.registration.NetworkingCompat;
import cn.neoforged.neoforge.client.event.RecipesReceivedEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 兼容层：把服务端按请求同步的配方实例发送给客户端，并在客户端触发 {@code RecipesReceivedEvent}。
 *
 * <p>原版只同步配方展示数据，像多配方（multi-recipe）这类需要配方实例的功能依赖此通道。</p>
 */
public final class RecipeSync {
  private static final Constructor<RecipeMap> RECIPE_MAP_CONSTRUCTOR = resolveRecipeMapConstructor();

  private RecipeSync() {
  }

  /** 在模组初始化阶段注册配方内容 payload 的客户端接收端。 */
  public static void registerClientbound() {
    NetworkingCompat.registerClientbound(RecipeContentPayload.TYPE, RecipeContentPayload.STREAM_CODEC, RecipeSync::handleClient);
  }

  /** 数据包同步事件完成后，按请求的配方类型把配方实例发给相关玩家。 */
  public static void send(MinecraftServer server, OnDatapackSyncEvent event) {
    Set<RecipeType<?>> types = event.getRecipeTypesToSend();
    if (types.isEmpty()) {
      return;
    }
    RecipeMap map = ((IRecipeManagerExtension) server.getRecipeManager()).recipeMap();
    List<RecipeHolder<?>> recipes = map.values().stream()
        .filter(holder -> types.contains(holder.value().getType()))
        .toList();
    RecipeContentPayload payload = new RecipeContentPayload(types, recipes);
    event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
  }

  private static void handleClient(RecipeContentPayload payload, IPayloadContext context) {
    context.enqueueWork(() -> {
      RecipeMap map = buildRecipeMap(payload.recipes());
      NeoForgeRegistrationBridge.post(new RecipesReceivedEvent(payload.recipeTypes(), map));
    });
  }

  /** 原版没有公开的“从列表构建客户端配方表”入口，这里复用其私有构造器。 */
  private static RecipeMap buildRecipeMap(List<RecipeHolder<?>> recipes) {
    ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> byType = ImmutableMultimap.builder();
    ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey = ImmutableMap.builder();
    for (RecipeHolder<?> holder : recipes) {
      byType.put(holder.value().getType(), holder);
      byKey.put(holder.id(), holder);
    }
    try {
      return RECIPE_MAP_CONSTRUCTOR.newInstance(byType.build(), byKey.build());
    } catch (ReflectiveOperationException exception) {
      throw new IllegalStateException("Failed to build client recipe map", exception);
    }
  }

  private static Constructor<RecipeMap> resolveRecipeMapConstructor() {
    try {
      Constructor<RecipeMap> constructor = RecipeMap.class.getDeclaredConstructor(Multimap.class, Map.class);
      constructor.setAccessible(true);
      return constructor;
    } catch (ReflectiveOperationException exception) {
      throw new ExceptionInInitializerError(exception);
    }
  }
}
