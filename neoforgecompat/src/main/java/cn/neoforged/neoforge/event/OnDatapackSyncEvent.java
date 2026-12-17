package cn.neoforged.neoforge.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.item.crafting.RecipeType;
import cn.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;

/**
 * NeoForge 兼容层：数据包同步事件。
 *
 * <p>Fabric 上由 {@code DatapackSyncHandler} 在玩家加入与 {@code /reload} 后触发。</p>
 */
public class OnDatapackSyncEvent extends Event {
  private final PlayerList playerList;
  @Nullable
  private final ServerPlayer player;
  private final Set<RecipeType<?>> recipeTypesToSend = new LinkedHashSet<>();

  public OnDatapackSyncEvent(PlayerList playerList, @Nullable ServerPlayer player) {
    this.playerList = playerList;
    this.player = player;
  }

  public PlayerList getPlayerList() {
    return playerList;
  }

  public Stream<ServerPlayer> getRelevantPlayers() {
    return player == null ? playerList.getPlayers().stream() : Stream.of(player);
  }

  @Nullable
  public ServerPlayer getPlayer() {
    return player;
  }

  public void sendRecipes(RecipeType<?>... recipeTypes) {
    Collections.addAll(recipeTypesToSend, recipeTypes);
  }

  public void sendRecipes(Iterable<RecipeType<?>> recipeTypes) {
    for (RecipeType<?> type : recipeTypes) {
      recipeTypesToSend.add(type);
    }
  }

  public Set<RecipeType<?>> getRecipeTypesToSend() {
    return Collections.unmodifiableSet(recipeTypesToSend);
  }
}
