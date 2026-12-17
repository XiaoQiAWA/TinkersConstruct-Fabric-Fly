package cn.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderOwner;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** NeoForge 兼容层：多个集合的并集。对应 JSON {@code {"type":"neoforge:or","values":[...]}}。 */
public class OrHolderSet<T> implements HolderSet<T> {
  private final List<HolderSet<T>> children;
  private List<Holder<T>> list;

  public OrHolderSet(List<HolderSet<T>> children) {
    this.children = List.copyOf(children);
  }

  private List<Holder<T>> getList() {
    if (list == null) {
      List<Holder<T>> result = new ArrayList<>();
      for (HolderSet<T> child : children) {
        for (Holder<T> holder : child) {
          if (!result.contains(holder)) {
            result.add(holder);
          }
        }
      }
      list = List.copyOf(result);
    }
    return list;
  }

  @Override
  public Stream<Holder<T>> stream() {
    return getList().stream();
  }

  @Override
  public java.util.Iterator<Holder<T>> iterator() {
    return getList().iterator();
  }

  @Override
  public int size() {
    return getList().size();
  }

  @Override
  public boolean isBound() {
    return children.stream().allMatch(HolderSet::isBound);
  }

  @Override
  public com.mojang.datafixers.util.Either<TagKey<T>, List<Holder<T>>> unwrap() {
    return com.mojang.datafixers.util.Either.right(getList());
  }

  @Override
  public Optional<Holder<T>> getRandomElement(RandomSource random) {
    List<Holder<T>> values = getList();
    return values.isEmpty() ? Optional.empty() : Optional.of(values.get(random.nextInt(values.size())));
  }

  @Override
  public Holder<T> get(int index) {
    return getList().get(index);
  }

  @Override
  public boolean contains(Holder<T> holder) {
    for (HolderSet<T> child : children) {
      if (child.contains(holder)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean canSerializeIn(HolderOwner<T> owner) {
    return children.stream().allMatch(child -> child.canSerializeIn(owner));
  }

  @Override
  public Optional<TagKey<T>> unwrapKey() {
    return Optional.empty();
  }

  @Override
  public String toString() {
    return "OrSet(" + children + ")";
  }
}
