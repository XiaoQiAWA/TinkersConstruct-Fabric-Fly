package cn.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** NeoForge 兼容层：集合补集 HolderSet。 */
public class NotHolderSet<T> implements HolderSet<T> {
  private final HolderLookup.RegistryLookup<T> registry;
  private final HolderSet<T> value;
  @Nullable
  private Set<Holder<T>> excluded;
  @Nullable
  private List<Holder<T>> list;

  public NotHolderSet(HolderLookup.RegistryLookup<T> registry, HolderSet<T> value) {
    this.registry = registry;
    this.value = value;
  }

  public HolderSet<T> value() {
    return value;
  }

  private Set<Holder<T>> excluded() {
    if (excluded == null) {
      excluded = value.stream().collect(Collectors.toSet());
    }
    return excluded;
  }

  private List<Holder<T>> getList() {
    if (list == null) {
      Set<Holder<T>> excluded = excluded();
      list = registry.listElements().filter(holder -> !excluded.contains(holder)).map(holder -> (Holder<T>) holder).toList();
    }
    return list;
  }

  @Override
  public java.util.Iterator<Holder<T>> iterator() {
    return getList().iterator();
  }

  @Override
  public Stream<Holder<T>> stream() {
    return getList().stream();
  }

  @Override
  public int size() {
    return getList().size();
  }

  @Override
  public boolean isBound() {
    return true;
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
    return !excluded().contains(holder);
  }

  @Override
  public boolean canSerializeIn(HolderOwner<T> owner) {
    return true;
  }

  @Override
  public Optional<TagKey<T>> unwrapKey() {
    return Optional.empty();
  }

  @Override
  public String toString() {
    return "NotSet(" + value + ")";
  }

  /** 保持资源键引用，便于调试。 */
  @SuppressWarnings("unchecked")
  public ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey() {
    return (ResourceKey<? extends net.minecraft.core.Registry<T>>) registry.key();
  }
}
