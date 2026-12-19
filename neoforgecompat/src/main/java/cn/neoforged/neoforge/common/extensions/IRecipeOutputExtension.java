package cn.neoforged.neoforge.common.extensions;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import cn.neoforged.neoforge.common.conditions.ICondition;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 兼容层：注入到 {@link RecipeOutput} 的 NeoForge 扩展。
 *
 * <p>原版输出接口一次写入单个配方；NeoForge 允许附带数据包条件。
 * 条件同时记录到线程上下文与按资源 ID 索引的映射中，后者供数据生成写出器写入
 * 配方与对应进度 JSON 的 {@code neoforge:conditions} 字段。</p>
 */
public interface IRecipeOutputExtension {
  ThreadLocal<List<ICondition>> ACTIVE_CONDITIONS = new ThreadLocal<>();
  Map<Identifier, List<ICondition>> GENERATED_CONDITIONS = new ConcurrentHashMap<>();

  /** 记录某个生成条目的数据包条件（配方与其对应进度共用）。 */
  static void recordConditions(ResourceKey<Recipe<?>> key, List<ICondition> conditions) {
    if (conditions.isEmpty()) {
      return;
    }
    Identifier id = key.identifier();
    GENERATED_CONDITIONS.put(id, conditions);
    // 配方自动生成的进度位于 recipes/<配方路径>
    GENERATED_CONDITIONS.put(Identifier.fromNamespaceAndPath(id.getNamespace(), "recipes/" + id.getPath()), conditions);
  }

  /** 查询某个生成条目（配方或进度）附加的条件。 */
  static List<ICondition> conditionsFor(Identifier id) {
    return GENERATED_CONDITIONS.getOrDefault(id, List.of());
  }

  /** 生成完成后清空记录，避免二次数据生成残留。 */
  static void clearRecordedConditions() {
    GENERATED_CONDITIONS.clear();
  }

  /** 携带数据包条件写入配方。 */
  default void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, AdvancementHolder advancement,
                      ICondition... conditions) {
    RecipeOutput self = (RecipeOutput) this;
    if (conditions.length == 0) {
      self.accept(key, recipe, advancement);
      return;
    }
    List<ICondition> conditionList = List.of(conditions);
    recordConditions(key, conditionList);
    List<ICondition> previous = ACTIVE_CONDITIONS.get();
    ACTIVE_CONDITIONS.set(conditionList);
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
