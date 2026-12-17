package cn.neoforged.neoforge.common.conditions;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ExtraCodecs;

import java.util.List;
import java.util.Optional;

/**
 * NeoForge 兼容层：携带条件求值上下文的 {@link RegistryOps}。
 *
 * <p>通过访问拓宽复用原版私有构造器。</p>
 */
public class ConditionalOps<T> extends RegistryOps<T> {
  /** 对象中保存条件的键。 */
  public static final String DEFAULT_CONDITIONS_KEY = "neoforge:conditions";
  /** 非映射值保存条件时的值键。 */
  public static final String CONDITIONAL_VALUE_KEY = "neoforge:value";

  private final ICondition.IContext context;

  public ConditionalOps(RegistryOps<T> ops, ICondition.IContext context) {
    super(ops.delegate, ops.getterProvider);
    this.context = context;
  }

  public ConditionalOps(DynamicOps<T> ops, HolderGetter.Provider getterProvider, ICondition.IContext context) {
    super(ops, getterProvider);
    this.context = context;
  }

  public static MapCodec<ICondition.IContext> retrieveContext() {
    return ExtraCodecs.retrieveContext(ops -> DataResult.success(
      ops instanceof ConditionalOps<?> conditional ? conditional.context : ICondition.IContext.EMPTY));
  }

  public static <T> Codec<Optional<T>> createConditionalCodec(Codec<T> ownerCodec) {
    return createConditionalCodec(ownerCodec, DEFAULT_CONDITIONS_KEY);
  }

  public static <T> Codec<Optional<T>> createConditionalCodec(Codec<T> ownerCodec, String conditionalsKey) {
    return createConditionalCodecWithConditions(ownerCodec, conditionalsKey)
      .xmap(r -> r.map(WithConditions::carrier), r -> r.map(i -> new WithConditions<>(List.of(), i)));
  }

  public static <T> Codec<Optional<WithConditions<T>>> createConditionalCodecWithConditions(Codec<T> ownerCodec) {
    return createConditionalCodecWithConditions(ownerCodec, DEFAULT_CONDITIONS_KEY);
  }

  public static <T> Codec<Optional<WithConditions<T>>> createConditionalCodecWithConditions(Codec<T> ownerCodec, String conditionalsKey) {
    return Codec.of(
      new ConditionalEncoder<>(conditionalsKey, ICondition.LIST_CODEC, ownerCodec),
      new ConditionalDecoder<>(conditionalsKey, ICondition.LIST_CODEC, retrieveContext().codec(), ownerCodec));
  }

  @Override
  @SuppressWarnings("unchecked")
  public <U> ConditionalOps<U> withParent(DynamicOps<U> parent) {
    return parent == this.delegate ? (ConditionalOps<U>) this : new ConditionalOps<>(parent, this.getterProvider, this.context);
  }

  private static final class ConditionalEncoder<A> implements Encoder<Optional<WithConditions<A>>> {
    private final String conditionalsPropertyKey;
    private final Codec<List<ICondition>> conditionsCodec;
    private final Encoder<A> innerCodec;

    private ConditionalEncoder(String conditionalsPropertyKey, Codec<List<ICondition>> conditionsCodec, Encoder<A> innerCodec) {
      this.conditionalsPropertyKey = conditionalsPropertyKey;
      this.conditionsCodec = conditionsCodec;
      this.innerCodec = innerCodec;
    }

    @Override
    public <T> DataResult<T> encode(Optional<WithConditions<A>> input, DynamicOps<T> ops, T prefix) {
      if (ops.compressMaps()) {
        return DataResult.error(() -> "Cannot use ConditionalCodec with compressing DynamicOps");
      }
      if (input.isEmpty()) {
        return DataResult.error(() -> "Cannot encode empty Optional with a ConditionalEncoder");
      }
      WithConditions<A> withConditions = input.get();
      if (withConditions.conditions().isEmpty()) {
        return innerCodec.encode(withConditions.carrier(), ops, prefix);
      }
      var recordBuilder = ops.mapBuilder();
      recordBuilder.add(conditionalsPropertyKey, conditionsCodec.encodeStart(ops, withConditions.conditions()));
      var encodedInner = innerCodec.encodeStart(ops, withConditions.carrier());
      return encodedInner.flatMap(inner -> ops.getMap(inner).map(innerMap -> {
        if (innerMap.get(conditionalsPropertyKey) != null || innerMap.get(CONDITIONAL_VALUE_KEY) != null) {
          return DataResult.<T>error(() -> "Cannot wrap a value that already uses the condition or value key with a ConditionalCodec.");
        }
        innerMap.entries().forEach(pair -> recordBuilder.add(pair.getFirst(), pair.getSecond()));
        return recordBuilder.build(prefix);
      }).result().orElseGet(() -> {
        recordBuilder.add(CONDITIONAL_VALUE_KEY, inner);
        return recordBuilder.build(prefix);
      }));
    }

    @Override
    public String toString() {
      return "Conditional[" + innerCodec + "]";
    }
  }

  private static final class ConditionalDecoder<A> implements Decoder<Optional<WithConditions<A>>> {
    private final String conditionalsPropertyKey;
    private final Codec<List<ICondition>> conditionsCodec;
    private final Codec<ICondition.IContext> contextCodec;
    private final Decoder<A> innerCodec;

    private ConditionalDecoder(String conditionalsPropertyKey, Codec<List<ICondition>> conditionsCodec,
                               Codec<ICondition.IContext> contextCodec, Decoder<A> innerCodec) {
      this.conditionalsPropertyKey = conditionalsPropertyKey;
      this.conditionsCodec = conditionsCodec;
      this.contextCodec = contextCodec;
      this.innerCodec = innerCodec;
    }

    @Override
    public <T> DataResult<Pair<Optional<WithConditions<A>>, T>> decode(DynamicOps<T> ops, T input) {
      if (ops.compressMaps()) {
        return DataResult.error(() -> "Cannot use ConditionalCodec with compressing DynamicOps");
      }
      return ops.getMap(input).map(inputMap -> {
        final T conditionsDataCarrier = inputMap.get(conditionalsPropertyKey);
        if (conditionsDataCarrier == null) {
          return innerCodec.decode(ops, input).map(result -> result.mapFirst(carrier -> Optional.of(new WithConditions<>(carrier))));
        }
        return conditionsCodec.decode(ops, conditionsDataCarrier).flatMap(conditionsCarrier -> {
          final List<ICondition> conditions = conditionsCarrier.getFirst();
          DataResult<Pair<ICondition.IContext, T>> contextResult = contextCodec.decode(ops, ops.emptyMap());
          return contextResult.flatMap(contextCarrier -> {
            ICondition.IContext context = contextCarrier.getFirst();
            final boolean conditionsMatch;
            try {
              conditionsMatch = conditions.stream().allMatch(condition -> condition.test(context));
            } catch (Throwable throwable) {
              return DataResult.error(throwable::getMessage);
            }
            if (!conditionsMatch) {
              return DataResult.success(Pair.of(Optional.empty(), input));
            }
            T valueDataCarrier = inputMap.get(CONDITIONAL_VALUE_KEY);
            DataResult<Pair<A, T>> innerResult;
            if (valueDataCarrier != null) {
              innerResult = innerCodec.decode(ops, valueDataCarrier);
            } else {
              T conditionalsKey = ops.createString(conditionalsPropertyKey);
              T mapForDecoding = ops.createMap(inputMap.entries().filter(pair -> !pair.getFirst().equals(conditionalsKey)));
              innerResult = innerCodec.decode(ops, mapForDecoding);
            }
            DataResult<Pair<Optional<WithConditions<A>>, T>> result = innerResult.map(
              decoded -> decoded.mapFirst(carrier -> Optional.of(new WithConditions<>(conditions, carrier))));
            return result;
          });
        });
      }).result().orElseGet(() ->
        innerCodec.decode(ops, input).map(result -> result.mapFirst(carrier -> Optional.of(new WithConditions<>(carrier)))));
    }
  }
}
