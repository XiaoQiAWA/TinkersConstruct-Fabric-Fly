package cn.neoforged.neoforge.common.crafting;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

/** NeoForge 兼容层：支持自定义配料的条件式/网络编解码器。 */
public final class IngredientCodecs {
  public static final String TYPE_KEY = "neoforge:ingredient_type";
  private static final int CUSTOM_INGREDIENT_MARKER = -1000;

  private static final Codec<ICustomIngredient> CUSTOM_CODEC = new Codec<>() {
    @Override
    public <T> DataResult<Pair<ICustomIngredient, T>> decode(DynamicOps<T> ops, T input) {
      return ops.getMap(input).flatMap(map -> {
        T typeKey = ops.createString(TYPE_KEY);
        T typeValue = map.get(typeKey);
        if (typeValue == null) {
          return DataResult.error(() -> "Missing custom ingredient type");
        }
        return Codec.STRING.parse(ops, typeValue).flatMap(typeName -> {
          Identifier id = Identifier.tryParse(typeName);
          IngredientType<?> type = id == null ? null : CustomIngredients.typeById(id);
          if (type == null) {
            return DataResult.error(() -> "Unknown custom ingredient type: " + typeName);
          }
          T remainder = ops.createMap(map.entries().filter(pair -> !pair.getFirst().equals(typeKey)));
          return ops.getMap(remainder).flatMap(mapLike -> ((com.mojang.serialization.MapCodec<ICustomIngredient>) type.codec()).decode(ops, mapLike))
            .map(result -> Pair.of((ICustomIngredient) result, input));
        });
      });
    }

    @Override
    public <T> DataResult<T> encode(ICustomIngredient input, DynamicOps<T> ops, T prefix) {
      IngredientType<?> type = input.getType();
      Identifier id = CustomIngredients.idForType(type);
      if (id == null) {
        return DataResult.error(() -> "Unregistered custom ingredient type");
      }
      @SuppressWarnings("unchecked")
      MapCodec<ICustomIngredient> typed = (MapCodec<ICustomIngredient>) type.codec();
      return typed.codec().encodeStart(ops, input).flatMap(encoded -> ops.getMap(encoded).flatMap(map -> {
        java.util.List<Pair<T, T>> entries = new java.util.ArrayList<>();
        entries.add(Pair.of(ops.createString(TYPE_KEY), ops.createString(id.toString())));
        map.entries().forEach(entries::add);
        return DataResult.success(ops.createMap(entries.stream()));
      }));
    }
  };

  public static final StreamCodec<RegistryFriendlyByteBuf, ICustomIngredient> CUSTOM_STREAM_CODEC = new StreamCodec<>() {
    @Override
    public ICustomIngredient decode(RegistryFriendlyByteBuf buffer) {
      Identifier id = buffer.readIdentifier();
      IngredientType<?> type = CustomIngredients.typeById(id);
      if (type == null) {
        throw new IllegalStateException("Unknown custom ingredient type: " + id);
      }
      return type.streamCodec().decode(buffer);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, ICustomIngredient value) {
      Identifier id = CustomIngredients.idForType(value.getType());
      if (id == null) {
        throw new IllegalStateException("Unregistered custom ingredient type");
      }
      buffer.writeIdentifier(id);
      @SuppressWarnings("unchecked")
      StreamCodec<? super RegistryFriendlyByteBuf, ICustomIngredient> codec =
        (StreamCodec<? super RegistryFriendlyByteBuf, ICustomIngredient>) value.getType().streamCodec();
      codec.encode(buffer, value);
    }
  };

  private IngredientCodecs() {
  }

  public static Codec<Ingredient> codec(Codec<Ingredient> vanillaCodec) {
    return Codec.xor(CUSTOM_CODEC, vanillaCodec).xmap(
      either -> either.map(ICustomIngredient::toVanilla, ingredient -> ingredient),
      ingredient -> {
        ICustomIngredient custom = CustomIngredients.get(ingredient);
        if (custom != null) {
          return Either.left(custom);
        }
        return Either.right(ingredient);
      });
  }

  public static StreamCodec<RegistryFriendlyByteBuf, Ingredient> streamCodec(StreamCodec<RegistryFriendlyByteBuf, Ingredient> vanillaCodec) {
    return new StreamCodec<>() {
      @Override
      public Ingredient decode(RegistryFriendlyByteBuf buffer) {
        int readerIndex = buffer.readerIndex();
        int marker = buffer.readVarInt();
        if (marker == CUSTOM_INGREDIENT_MARKER) {
          return CUSTOM_STREAM_CODEC.decode(buffer).toVanilla();
        }
        buffer.readerIndex(readerIndex);
        return vanillaCodec.decode(buffer);
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, Ingredient ingredient) {
        ICustomIngredient custom = CustomIngredients.get(ingredient);
        if (custom != null) {
          buffer.writeVarInt(CUSTOM_INGREDIENT_MARKER);
          CUSTOM_STREAM_CODEC.encode(buffer, custom);
        } else {
          vanillaCodec.encode(buffer, ingredient);
        }
      }
    };
  }

  public static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> optionalStreamCodec(
    StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> vanillaCodec) {
    return new StreamCodec<>() {
      @Override
      public Optional<Ingredient> decode(RegistryFriendlyByteBuf buffer) {
        int readerIndex = buffer.readerIndex();
        int marker = buffer.readVarInt();
        if (marker == CUSTOM_INGREDIENT_MARKER) {
          return Optional.of(CUSTOM_STREAM_CODEC.decode(buffer).toVanilla());
        }
        buffer.readerIndex(readerIndex);
        return vanillaCodec.decode(buffer);
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, Optional<Ingredient> ingredient) {
        ICustomIngredient custom = ingredient.map(CustomIngredients::get).orElse(null);
        if (custom != null) {
          buffer.writeVarInt(CUSTOM_INGREDIENT_MARKER);
          CUSTOM_STREAM_CODEC.encode(buffer, custom);
        } else {
          vanillaCodec.encode(buffer, ingredient);
        }
      }
    };
  }
}
