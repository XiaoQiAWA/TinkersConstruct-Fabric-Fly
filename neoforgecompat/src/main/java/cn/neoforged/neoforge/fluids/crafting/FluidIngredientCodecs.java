package cn.neoforged.neoforge.fluids.crafting;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.registries.CustomRegistries;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;

/** NeoForge 兼容层：流体配料编解码器。 */
public final class FluidIngredientCodecs {
  static final String TYPE_KEY = "neoforge:ingredient_type";
  private static final Identifier SIMPLE_ID = Identifier.fromNamespaceAndPath("neoforge", "simple");

  private static FluidIngredientType<SimpleFluidIngredient> simpleType;

  private FluidIngredientCodecs() {
  }

  public static FluidIngredientType<SimpleFluidIngredient> simpleType() {
    if (simpleType == null) {
      MapCodec<SimpleFluidIngredient> erroring = new MapCodec<>() {
        @Override
        public <T> java.util.stream.Stream<T> keys(DynamicOps<T> ops) {
          return java.util.stream.Stream.empty();
        }

        @Override
        public <T> DataResult<SimpleFluidIngredient> decode(DynamicOps<T> ops, com.mojang.serialization.MapLike<T> map) {
          return DataResult.error(() -> "Simple fluid ingredients cannot be decoded using map syntax!");
        }

        @Override
        public <T> com.mojang.serialization.RecordBuilder<T> encode(SimpleFluidIngredient input, DynamicOps<T> ops,
                                                                    com.mojang.serialization.RecordBuilder<T> builder) {
          return builder.withErrorsFrom(DataResult.error(() -> "Simple fluid ingredients must use the simple syntax"));
        }
      };
      simpleType = new FluidIngredientType<>(erroring, SimpleFluidIngredient.CONTENTS_STREAM_CODEC);
    }
    return simpleType;
  }

  private static final Codec<FluidIngredient> CUSTOM_CODEC = new Codec<>() {
    @Override
    public <T> DataResult<Pair<FluidIngredient, T>> decode(DynamicOps<T> ops, T input) {
      return ops.getMap(input).flatMap(map -> {
        T typeKey = ops.createString(TYPE_KEY);
        T typeValue = map.get(typeKey);
        if (typeValue == null) {
          return DataResult.error(() -> "Missing fluid ingredient type");
        }
        return Codec.STRING.parse(ops, typeValue).flatMap(typeName -> {
          Identifier id = Identifier.tryParse(typeName);
          FluidIngredientType<?> type = id == null ? null : typeById(id);
          if (type == null) {
            return DataResult.error(() -> "Unknown fluid ingredient type: " + typeName);
          }
          T remainder = ops.createMap(map.entries().filter(pair -> !pair.getFirst().equals(typeKey)));
          return ops.getMap(remainder).flatMap(mapLike -> ((com.mojang.serialization.MapCodec<FluidIngredient>) type.codec()).decode(ops, mapLike))
            .map(result -> Pair.of((FluidIngredient) result, input));
        });
      });
    }

    @Override
    public <T> DataResult<T> encode(FluidIngredient input, DynamicOps<T> ops, T prefix) {
      FluidIngredientType<?> type = input.getType();
      Identifier id = idForType(type);
      if (id == null) {
        return DataResult.error(() -> "Unregistered fluid ingredient type");
      }
      @SuppressWarnings("unchecked")
      MapCodec<FluidIngredient> typed = (MapCodec<FluidIngredient>) type.codec();
      return typed.codec().encodeStart(ops, input).flatMap(encoded -> ops.getMap(encoded).flatMap(map -> {
        java.util.List<Pair<T, T>> entries = new java.util.ArrayList<>();
        entries.add(Pair.of(ops.createString(TYPE_KEY), ops.createString(id.toString())));
        map.entries().forEach(entries::add);
        return DataResult.success(ops.createMap(entries.stream()));
      }));
    }
  };

  public static Codec<FluidIngredient> codec() {
    return Codec.xor(CUSTOM_CODEC, Codec.lazyInitialized(() -> SimpleFluidIngredient.CODEC))
      .xmap(either -> either.map(ingredient -> ingredient, ingredient -> ingredient),
        ingredient -> ingredient instanceof SimpleFluidIngredient simple ? Either.right(simple) : Either.left(ingredient));
  }

  public static StreamCodec<RegistryFriendlyByteBuf, FluidIngredient> streamCodec() {
    return new StreamCodec<>() {
      @Override
      public FluidIngredient decode(RegistryFriendlyByteBuf buffer) {
        Identifier id = buffer.readIdentifier();
        if (id.equals(SIMPLE_ID)) {
          return SimpleFluidIngredient.CONTENTS_STREAM_CODEC.decode(buffer);
        }
        FluidIngredientType<?> type = typeById(id);
        if (type == null) {
          throw new IllegalStateException("Unknown fluid ingredient type: " + id);
        }
        return type.streamCodec().decode(buffer);
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buffer, FluidIngredient ingredient) {
        if (ingredient instanceof SimpleFluidIngredient simple) {
          buffer.writeIdentifier(SIMPLE_ID);
          SimpleFluidIngredient.CONTENTS_STREAM_CODEC.encode(buffer, simple);
          return;
        }
        Identifier id = idForType(ingredient.getType());
        if (id == null) {
          throw new IllegalStateException("Unregistered fluid ingredient type");
        }
        buffer.writeIdentifier(id);
        @SuppressWarnings("unchecked")
        StreamCodec<? super RegistryFriendlyByteBuf, FluidIngredient> codec =
          (StreamCodec<? super RegistryFriendlyByteBuf, FluidIngredient>) ingredient.getType().streamCodec();
        codec.encode(buffer, ingredient);
      }
    };
  }

  @SuppressWarnings("unchecked")
  private static FluidIngredientType<?> typeById(Identifier id) {
    return CustomRegistries.<FluidIngredientType<?>>get(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES, id).orElse(null);
  }

  private static Identifier idForType(FluidIngredientType<?> type) {
    for (Map.Entry<Identifier, FluidIngredientType<?>> entry : CustomRegistries.<FluidIngredientType<?>>values(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES).entrySet()) {
      if (entry.getValue() == type) {
        return entry.getKey();
      }
    }
    return null;
  }
}
