package cn.neoforged.neoforge.common.extensions;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import cn.neoforged.neoforge.common.conditions.ICondition;

import java.util.List;

/**
 * 兼容层：注入到 {@link RecipeOutput} 的 NeoForge 扩展。
 *
 * <p>原版输出接口一次写入单个配方；NeoForge 允许附带数据包条件。
 * 这里把条件记录在线程上下文中，供数据生成钩子写入配方 JSON。</p>
 */
public interface IRecipeOutputExtension {
  ThreadLocal<List<ICondition>> ACTIVE_CONDITIONS = new ThreadLocal<>();

  /** 携带数据包条件写入配方。 */
  default void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, AdvancementHolder advancement,
                      ICondition... conditions) {
    RecipeOutput self = (RecipeOutput) this;
    if (conditions.length == 0) {
      self.accept(key, recipe, advancement);
      return;
    }
    List<ICondition> previous = ACTIVE_CONDITIONS.get();
    ACTIVE_CONDITIONS.set(List.of(conditions));
    try {
      self.accept(key, recipe, advancement);
    } finally {
      if (previous == null) {
        ACTIVE_CONDITIONS.remove();
      } else {
        ACTIVE_CONDITIONS.set(previous);
      }
    }
  }

  /** 返回一个附加了条件输出的包装。 */
  default RecipeOutput withConditions(ICondition... conditions) {
    RecipeOutput self = (RecipeOutput) this;
    return new RecipeOutput() {
      @Override
      public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, AdvancementHolder advancement) {
        self.accept(key, recipe, advancement, conditions);
      }

      @Override
      public net.minecraft.advancements.Advancement.Builder advancement() {
        return self.advancement();
      }

      @Override
      public <S> net.minecraft.core.HolderGetter<S> lookup(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
        return self.lookup(key);
      }

      @Override
      public <S> java.util.stream.Stream<net.minecraft.core.Holder.Reference<S>> listContextElements(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends S>> key) {
        return self.listContextElements(key);
      }
    };
  }

  /** 当前线程正在写入的配方条件。 */
  @SuppressWarnings("unchecked")
  static ICondition[] currentConditions() {
    List<ICondition> conditions = ACTIVE_CONDITIONS.get();
    return conditions == null ? new ICondition[0] : conditions.toArray(new ICondition[0]);
  }
}
