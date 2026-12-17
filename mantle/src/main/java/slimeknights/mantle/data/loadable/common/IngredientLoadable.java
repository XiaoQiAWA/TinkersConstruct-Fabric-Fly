package slimeknights.mantle.data.loadable.common;

import net.minecraft.core.HolderGetter;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import cn.neoforged.neoforge.common.crafting.IngredientCodecs;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.Optional;

/** Loadable backed by the native Minecraft/NeoForge ingredient codec. */
public enum IngredientLoadable implements Loadable<Ingredient> {
  ALLOW_EMPTY,
  DISALLOW_EMPTY;

  /**
   * 支持自定义配料的 JSON 编解码器。
   *
   * <p>兼容层已通过 Mixin 把 {@link Ingredient#CODEC} 替换为 NeoForge 版本，
   * 这里直接复用，避免二次包装导致 xor 的两支同时成功。</p>
   */
  public static final com.mojang.serialization.Codec<Ingredient> NATIVE_CODEC = Ingredient.CODEC;
  /** 支持自定义配料的网络编解码器。 */
  public static final StreamCodec<RegistryFriendlyByteBuf, Ingredient> NATIVE_STREAM_CODEC =
    Ingredient.CONTENTS_STREAM_CODEC;

  /** Shared empty ingredient used by optional recipe fields and their network form. */
  public static final Ingredient EMPTY_INGREDIENT = Ingredient.of(HolderSet.emptyNamed(
    BuiltInRegistries.ITEM,
    TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mantle", "__empty"))));

  /** Registry operations active while a Gson-backed codec is decoding. */
  private static final ThreadLocal<DynamicOps<?>> ACTIVE_OPS = new ThreadLocal<>();
  /** Built-in registry context for standalone Gson callers such as client book data. */
  private static final RegistryAccess BUILTIN_REGISTRY_ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

  /**
   * Binds native codec operations for Gson adapters. Gson does not expose
   * DynamicOps, so the adapter carries the current registry lookup explicitly.
   */
  public static Scope pushOps(DynamicOps<?> ops) {
    DynamicOps<?> previous = ACTIVE_OPS.get();
    ACTIVE_OPS.set(ops);
    return new Scope(previous);
  }

  /** Native operations associated with a legacy Gson adapter, when one is active. */
  public static DynamicOps<?> activeOps() {
    return ACTIVE_OPS.get();
  }

  public static final class Scope implements AutoCloseable {
    private final DynamicOps<?> previous;

    private Scope(DynamicOps<?> previous) {
      this.previous = previous;
    }

    @Override
    public void close() {
      if (previous == null) {
        ACTIVE_OPS.remove();
      } else {
        ACTIVE_OPS.set(previous);
      }
    }
  }

  @Override
  public Ingredient convert(JsonElement element, String key, TypedMap context) {
    RegistryAccess registryAccess = context.get(ContextKey.REGISTRY_ACCESS);
    HolderGetter.Provider registryLookup = context.get(ContextKey.REGISTRY_LOOKUP);
    if (registryLookup == null && registryAccess == null && ACTIVE_OPS.get() instanceof RegistryOps<?> activeOps) {
      registryLookup = activeOps.getterProvider;
    }
    DynamicOps<JsonElement> ops = registryLookup != null ? RegistryOps.create(JsonOps.INSTANCE, registryLookup)
      : RegistryOps.create(JsonOps.INSTANCE, registryAccess == null ? BUILTIN_REGISTRY_ACCESS : registryAccess);
    return NATIVE_CODEC.parse(ops, element)
      .getOrThrow(message -> new JsonParseException("Invalid " + key + ": " + message));
  }

  @Override
  public JsonElement serialize(Ingredient object) {
    // Custom ingredients deliberately do not expose a vanilla HolderSet.
    if (cn.neoforged.neoforge.common.crafting.CustomIngredients.get(object) != null) {
      DynamicOps<?> activeOps = ACTIVE_OPS.get();
      return activeOps == null
        ? NATIVE_CODEC.encodeStart(JsonOps.INSTANCE, object).getOrThrow()
        : serializeWithOps(activeOps, object);
    }
    // A named holder set has a concrete tag identity even while datagen is
    // still constructing that tag. Only direct ingredients may be empty here.
    if (this == DISALLOW_EMPTY && cn.neoforged.neoforge.common.crafting.CustomIngredients.values(object).unwrapKey().isEmpty() && object.isEmpty()) {
      throw new IllegalArgumentException("Ingredient cannot be empty");
    }
    Optional<TagKey<Item>> namedTag = cn.neoforged.neoforge.common.crafting.CustomIngredients.values(object).unwrapKey();
    if (namedTag.isPresent()) {
      return TagKey.hashedCodec(Registries.ITEM).encodeStart(JsonOps.INSTANCE, namedTag.get()).getOrThrow();
    }
    DynamicOps<?> activeOps = ACTIVE_OPS.get();
    return activeOps == null
      ? NATIVE_CODEC.encodeStart(JsonOps.INSTANCE, object).getOrThrow()
      : serializeWithOps(activeOps, object);
  }

  @Override
  public JsonElement serialize(Ingredient object, TypedMap context) {
    if (cn.neoforged.neoforge.common.crafting.CustomIngredients.get(object) == null
      && cn.neoforged.neoforge.common.crafting.CustomIngredients.values(object).unwrapKey().isPresent()) {
      return serialize(object);
    }
    if (!context.containsKey(ContextKey.REGISTRY_LOOKUP) && !context.containsKey(ContextKey.REGISTRY_ACCESS)) {
      return serialize(object);
    }
    if (cn.neoforged.neoforge.common.crafting.CustomIngredients.get(object) == null && this == DISALLOW_EMPTY
      && cn.neoforged.neoforge.common.crafting.CustomIngredients.values(object).unwrapKey().isEmpty() && object.isEmpty()) {
      throw new IllegalArgumentException("Ingredient cannot be empty");
    }
    return NATIVE_CODEC.encodeStart(ContextKey.optionalRegistryOps(context), object).getOrThrow();
  }

  /** Encodes an ingredient with the registry context supplied to a Gson adapter. */
  private static <T> JsonElement serializeWithOps(DynamicOps<T> ops, Ingredient object) {
    T encoded = NATIVE_CODEC.encodeStart(ops, object).getOrThrow();
    return ops.convertTo(JsonOps.INSTANCE, encoded);
  }

  @Override
  public Ingredient decode(FriendlyByteBuf buffer, TypedMap context) {
    if (this == ALLOW_EMPTY) {
      return buffer.readBoolean() ? NATIVE_STREAM_CODEC.decode((RegistryFriendlyByteBuf)buffer) : EMPTY_INGREDIENT;
    }
    return NATIVE_STREAM_CODEC.decode((RegistryFriendlyByteBuf)buffer);
  }

  @Override
  public void encode(FriendlyByteBuf buffer, Ingredient object) {
    if (this == ALLOW_EMPTY) {
      boolean present = object != EMPTY_INGREDIENT;
      buffer.writeBoolean(present);
      if (!present) {
        return;
      }
      NATIVE_STREAM_CODEC.encode((RegistryFriendlyByteBuf)buffer, materializeForNetwork(object));
      return;
    }
    NATIVE_STREAM_CODEC.encode((RegistryFriendlyByteBuf)buffer, materializeForNetwork(object));
  }

  /**
   * Recipe payloads are decoded before the client has bound named item tags.
   * Send resolved item holders; the server remains authoritative for matching.
   */
  private static Ingredient materializeForNetwork(Ingredient ingredient) {
    try {
      return Ingredient.of(ingredient.items().map(holder -> (ItemLike) holder.value()));
    } catch (UnsupportedOperationException exception) {
      return ingredient;
    }
  }
}
