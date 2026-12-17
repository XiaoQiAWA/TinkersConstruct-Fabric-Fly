package cn.neoforged.neoforge.common.conditions;

import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.TagKey;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 兼容层：数据包条件（{@code neoforge:conditions}）在注册表加载阶段的通用支持。
 *
 * <p>NeoForge 在 {@code ResourceManagerRegistryLoadTask} 里用 {@link ConditionalOps}
 * 包装 ops，并把条件不满足的条目跳过。这里提供等价的判定与跳过标记。</p>
 */
public final class ConditionalResourceSupport {
  /** 跳过标记：注册表加载任务看到这个异常时忽略该条目，不计入加载错误。 */
  public static final Exception SKIPPED = new Exception("Skipped due to unmet conditions");

  private ConditionalResourceSupport() {
  }

  /** 判断某个条目是否因条件不满足而被跳过。 */
  public static boolean isSkipped(Either<?, Exception> value) {
    return value.right().orElse(null) == SKIPPED;
  }

  /** 用条件上下文包装 ops，供读取 {@link ConditionalOps#retrieveContext()} 的编解码器使用。 */
  public static RegistryOps<JsonElement> wrap(RegistryOps<JsonElement> ops) {
    return new ConditionalOps<>(ops, new RegistryConditionContext(ops.getterProvider));
  }

  /** 读取并求值 JSON 中的条件；任一条件不满足返回 {@code true}。 */
  public static boolean shouldSkip(RegistryOps<JsonElement> ops, JsonElement json) {
    if (json == null || !json.isJsonObject()) {
      return false;
    }
    JsonElement conditionsJson = json.getAsJsonObject().get(ConditionalOps.DEFAULT_CONDITIONS_KEY);
    if (conditionsJson == null) {
      return false;
    }
    List<ICondition> conditions = ICondition.LIST_CODEC.parse(ops, conditionsJson)
      .getOrThrow(error -> new IllegalStateException("Failed to parse conditions: " + error));
    if (conditions.isEmpty()) {
      return false;
    }
    ICondition.IContext context = new RegistryConditionContext(ops.getterProvider);
    for (ICondition condition : conditions) {
      if (!condition.test(context)) {
        return true;
      }
    }
    return false;
  }

  /** 基于当前注册表查找实现的条件上下文。 */
  private record RegistryConditionContext(HolderGetter.Provider getterProvider) implements ICondition.IContext {
    @Override
    public <T> boolean isTagLoaded(TagKey<T> key) {
      return find(key).isPresent();
    }

    @Override
    public <T> Collection<Holder<T>> getTag(TagKey<T> key) {
      return find(key).<Collection<Holder<T>>>map(set -> set.stream().toList()).orElse(List.of());
    }

    @Override
    public HolderGetter.Provider registries() {
      return getterProvider == null ? ICondition.IContext.EMPTY.registries() : getterProvider;
    }

    private <T> Optional<HolderSet.Named<T>> find(TagKey<T> key) {
      if (getterProvider == null) {
        return Optional.empty();
      }
      return getterProvider.lookup(key.registry()).flatMap(lookup -> lookup.get(key));
    }
  }
}
