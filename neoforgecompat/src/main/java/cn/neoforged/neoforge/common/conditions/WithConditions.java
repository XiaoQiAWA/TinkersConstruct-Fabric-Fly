package cn.neoforged.neoforge.common.conditions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** NeoForge 兼容层：带条件的数据载体。 */
public record WithConditions<A>(List<ICondition> conditions, A carrier) {
  public WithConditions(A carrier, ICondition... conditions) {
    this(List.of(conditions), carrier);
  }

  public WithConditions(A carrier) {
    this(List.of(), carrier);
  }

  public static <A> Builder<A> builder(A carrier) {
    return new Builder<A>().withCarrier(carrier);
  }

  public static class Builder<T> {
    private final List<ICondition> conditions = new ArrayList<>();
    private T carrier;

    public Builder<T> addCondition(ICondition... condition) {
      this.conditions.addAll(List.of(condition));
      return this;
    }

    public Builder<T> addCondition(Collection<ICondition> conditions) {
      this.conditions.addAll(conditions);
      return this;
    }

    public Builder<T> withCarrier(T carrier) {
      this.carrier = carrier;
      return this;
    }

    public WithConditions<T> build() {
      if (carrier == null) {
        throw new IllegalArgumentException("You need to supply a carrier to create a WithConditions");
      }
      return new WithConditions<>(List.copyOf(conditions), carrier);
    }
  }
}
