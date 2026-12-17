package cn.neoforged.neoforge.registries.holdersets;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * NeoForge 兼容层：带 {@code type} 字段的 HolderSet 解码。
 *
 * <p>对应 NeoForge 对原版 HolderSet codec 的补丁：NeoForge 允许
 * {@code {"type":"neoforge:not","value":"minecraft:water"}} 这类组合集合写法，
 * 原版只会把它当成标签/数组解析。</p>
 */
public final class HolderSetTypes {
  public static final String TYPE_KEY = "type";
  public static final String VALUE_KEY = "value";
  public static final String VALUES_KEY = "values";
  private static final Identifier NOT = Identifier.fromNamespaceAndPath("neoforge", "not");
  private static final Identifier AND = Identifier.fromNamespaceAndPath("neoforge", "and");
  private static final Identifier OR = Identifier.fromNamespaceAndPath("neoforge", "or");
  private static final Identifier ANY = Identifier.fromNamespaceAndPath("neoforge", "any");

  private HolderSetTypes() {
  }

  /**
   * 尝试按 {@code type} 解析 HolderSet；不是自定义集合语法时返回 {@code null}，交还原版处理。
   */
  @Nullable
  public static <E, T> DataResult<HolderSet<E>> decode(DynamicOps<T> ops, T input, ResourceKey<? extends Registry<E>> registryKey,
                                                      Codec<Either<TagKey<E>, List<Holder<E>>>> defaultCodec) {
    if (!(ops instanceof RegistryOps<T> registryOps)) {
      return null;
    }
    MapLike<T> map = ops.getMap(input).result().orElse(null);
    if (map == null) {
      return null;
    }
    T typeValue = map.get(ops.createString(TYPE_KEY));
    if (typeValue == null) {
      return null;
    }
    Identifier type = Codec.STRING.parse(ops, typeValue)
      .result().map(Identifier::tryParse).orElse(null);
    if (!NOT.equals(type) && !AND.equals(type) && !OR.equals(type) && !ANY.equals(type)) {
      return null;
    }
    HolderGetter<E> getter = registryOps.getterProvider.lookup(registryKey).orElse(null);
    if (!(getter instanceof HolderLookup.RegistryLookup<E> lookup)) {
      return DataResult.error(() -> "Missing registry lookup for holder set type " + type);
    }
    if (ANY.equals(type)) {
      return DataResult.success(new AnyHolderSet<>(lookup));
    }
    if (NOT.equals(type)) {
      T value = map.get(ops.createString(VALUE_KEY));
      if (value == null) {
        return DataResult.error(() -> "Missing holder set value");
      }
      return decodeNested(ops, value, registryKey, defaultCodec, lookup)
        .map(child -> (HolderSet<E>) new NotHolderSet<>(lookup, child));
    }
    T values = map.get(ops.createString(VALUES_KEY));
    if (values == null) {
      return DataResult.error(() -> "Missing holder set values");
    }
    DataResult<Stream<T>> streamResult = ops.getStream(values);
    List<T> elements = streamResult.result().map(Stream::toList).orElse(null);
    if (elements == null) {
      return DataResult.error(() -> "Invalid holder set values");
    }
    List<HolderSet<E>> children = new ArrayList<>(elements.size());
    for (T element : elements) {
      DataResult<HolderSet<E>> child = decodeNested(ops, element, registryKey, defaultCodec, lookup);
      HolderSet<E> set = child.result().orElse(null);
      if (set == null) {
        return DataResult.error(() -> "Invalid nested holder set");
      }
      children.add(set);
    }
    return DataResult.success(OR.equals(type) ? new OrHolderSet<>(children) : new AndHolderSet<>(children));
  }

  /** 递归解析嵌套集合：自定义语法优先，否则按标签/元素列表解析。 */
  private static <E, T> DataResult<HolderSet<E>> decodeNested(DynamicOps<T> ops, T input, ResourceKey<? extends Registry<E>> registryKey,
                                                             Codec<Either<TagKey<E>, List<Holder<E>>>> defaultCodec,
                                                             HolderLookup.RegistryLookup<E> lookup) {
    DataResult<HolderSet<E>> typed = decode(ops, input, registryKey, defaultCodec);
    if (typed != null) {
      return typed;
    }
    return defaultCodec.decode(ops, input).flatMap(pair -> {
      Either<TagKey<E>, List<Holder<E>>> either = pair.getFirst();
      TagKey<E> tag = either.left().orElse(null);
      if (tag != null) {
        HolderSet.Named<E> named = lookup.get(tag).orElse(null);
        return DataResult.success(named != null ? named : HolderSet.emptyNamed(lookup, tag));
      }
      List<Holder<E>> list = either.right().orElse(List.of());
      return DataResult.success(list.isEmpty() ? HolderSet.empty() : HolderSet.direct(list));
    });
  }
}
