package cn.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderOwner;
import net.minecraft.tags.TagKey;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** NeoForge 兼容层：注册表中的全部元素。对应 JSON {@code {"type":"neoforge:any"}}。 */
public class AnyHolderSet<T> implements HolderSet<T> {
  private final HolderLookup.RegistryLookup<T> registry;
  private List<Holder<T>> list;

  public AnyHolderSet(HolderLookup.RegistryLookup<T> registry) {
    this.registry = registry;
  }

  @SuppressWarnings("unchecked")
  private List<Holder<T>> getList() {
    if (list == null) {
      list = registry.listElements().map(holder -> (Holder<T>) holder).toList();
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
    return true;
  }

  @Override
  public com.mojang.datafixers.util.Either<TagKey<T>, List<Holder<T>>> unwrap() {
    return com.mojang.datafixers.util.Either.right(getList());
  }

  @Override
  public Optional<Holder<T>> getRandomElement(net.minecraft.util.RandomSource random) {
    List<Holder<T>> values = getList();
    return values.isEmpty() ? Optional.empty() : Optional.of(values.get(random.nextInt(values.size())));
  }

  @Override
  public Holder<T> get(int index) {
    return getList().get(index);
  }

  @Override
  public boolean contains(Holder<T> holder) {
    return getList().contains(holder);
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
    return "AnySet(" + registry.key() + ")";
  }
}
