package cn.neoforged.neoforge.network.payload;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * NeoForge 兼容层：原版只同步配方展示数据，这里用于把配方实例本身发给客户端。
 *
 * <p>对应 NeoForge 的 {@code RecipeContentPayload}，客户端收到后触发
 * {@code RecipesReceivedEvent}，供依赖模组查询配方实例。</p>
 */
public record RecipeContentPayload(Set<RecipeType<?>> recipeTypes, List<RecipeHolder<?>> recipes) implements CustomPacketPayload {
  public static final Type<RecipeContentPayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath("neoforgeapi-fabric", "recipe_content"));

  public static final StreamCodec<RegistryFriendlyByteBuf, RecipeContentPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.registry(Registries.RECIPE_TYPE).apply(ByteBufCodecs.collection(HashSet::new)), RecipeContentPayload::recipeTypes,
      RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list()), RecipeContentPayload::recipes,
      RecipeContentPayload::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
