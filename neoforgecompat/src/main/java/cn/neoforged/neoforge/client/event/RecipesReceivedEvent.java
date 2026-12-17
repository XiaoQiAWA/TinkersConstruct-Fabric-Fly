package cn.neoforged.neoforge.client.event;

import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import cn.neoforged.bus.api.Event;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * NeoForge 兼容层：客户端收到服务端配方数据后触发。
 *
 * <p>Fabric 的配方同步只包含原版配方展示数据，因此这里由 {@code RecipesHandler}
 * 在主线程解析配方包后触发。</p>
 */
public class RecipesReceivedEvent extends Event {
  private final Set<RecipeType<?>> recipeTypes;
  private final RecipeMap recipeMap;

  public RecipesReceivedEvent(Set<RecipeType<?>> recipeTypes, RecipeMap recipeMap) {
    this.recipeTypes = Collections.unmodifiableSet(new LinkedHashSet<>(recipeTypes));
    this.recipeMap = recipeMap;
  }

  public Set<RecipeType<?>> getRecipeTypes() {
    return recipeTypes;
  }

  public RecipeMap getRecipeMap() {
    return recipeMap;
  }
}
