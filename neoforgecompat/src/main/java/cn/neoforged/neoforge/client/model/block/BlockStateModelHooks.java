package cn.neoforged.neoforge.client.model.block;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.client.renderer.block.dispatch.multipart.Condition;
import net.minecraft.client.renderer.block.dispatch.multipart.Selector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import cn.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import cn.neoforged.neoforge.registries.CustomRegistries;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * NeoForge 兼容层：把自定义 blockstate 模型类型接入原版模型加载流程。
 *
 * <p>NeoForge 通过补丁让 blockstate 的 {@code variants}/{@code multipart} 支持
 * {@code type} 字段，并允许整个 blockstate 文件使用自定义定义。这里用等价的
 * 编解码器替换原版静态字段实现相同行为。</p>
 */
public final class BlockStateModelHooks {
  private static final Map<BlockStateModelDispatcher, CustomBlockModelDefinition> DEFINITIONS = new IdentityHashMap<>();
  private static Codec<BlockStateModel.Unbaked> unbakedCodec;

  private BlockStateModelHooks() {
  }

  public static Codec<BlockStateModel.Unbaked> unbakedCodec() {
    if (unbakedCodec == null) {
      unbakedCodec = makeUnbakedCodec();
    }
    return unbakedCodec;
  }

  /** 单个模型：带 type 时走自定义注册表，否则按原版 Variant 解析。 */
  public static MapCodec<Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>> singleModelCodec() {
    return new MapCodec<>() {
      @Override
      public <T> Stream<T> keys(DynamicOps<T> ops) {
        return Stream.of(ops.createString("type"), ops.createString("model"));
      }

      @Override
      public <T> DataResult<Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>> decode(DynamicOps<T> ops,
                                                                                               MapLike<T> input) {
        T type = input.get("type");
        if (type != null) {
          Optional<String> text = ops.getStringValue(type).result();
          if (text.isPresent()) {
            Identifier id = Identifier.tryParse(text.get());
            if (id != null) {
              MapCodec<? extends CustomUnbakedBlockStateModel> codec = CustomRegistries.get(
                NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, id).orElse(null);
              if (codec != null) {
                return decodeCustom(codec, ops, input);
              }
            }
          }
        }
        return Variant.CODEC.parse(ops, ops.createMap(input.entries()))
          .map(variant -> Either.<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>right(new SingleVariant.Unbaked(variant)));
      }

      @Override
      public <T> RecordBuilder<T> encode(Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked> input,
                                         DynamicOps<T> ops, RecordBuilder<T> prefix) {
        return input.map(model -> encodeCustom(model, ops, prefix),
          single -> Variant.MAP_CODEC.encode(single.variant(), ops, prefix));
      }
    };
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static <T> DataResult<Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>> decodeCustom(
    MapCodec<? extends CustomUnbakedBlockStateModel> codec, DynamicOps<T> ops, MapLike<T> input) {
    return ((MapCodec) codec).decode(ops, input).map(Either::left);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static <T> RecordBuilder<T> encodeCustom(CustomUnbakedBlockStateModel model, DynamicOps<T> ops,
                                                   RecordBuilder<T> prefix) {
    return ((MapCodec) model.codec()).encode(model, ops, prefix);
  }

  /** 原版 variants 的单个/加权模型编码器，额外支持自定义模型。 */
  public static Codec<BlockStateModel.Unbaked> makeUnbakedCodec() {
    MapCodec<Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>> single = singleModelCodec();
    Codec<Weighted<Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>>> element = RecordCodecBuilder.create(
      instance -> instance.group(
          single.forGetter(Weighted::value),
          ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter(Weighted::weight))
        .apply(instance, Weighted::new));
    Codec<WeightedVariants.Unbaked> weighted = ExtraCodecs.nonEmptyList(element.listOf()).flatComapMap(
      list -> new WeightedVariants.Unbaked(WeightedList.of(list.stream()
        .map(weightedEntry -> weightedEntry.map(entry -> entry.map(
          model -> (BlockStateModel.Unbaked) model,
          singleVariant -> (BlockStateModel.Unbaked) singleVariant)))
        .toList())),
      unbaked -> {
        List<Weighted<Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>>> result = new ArrayList<>();
        for (Weighted<BlockStateModel.Unbaked> entry : unbaked.entries().unwrap()) {
          if (entry.value() instanceof CustomUnbakedBlockStateModel model) {
            result.add(new Weighted<>(Either.left(model), entry.weight()));
          } else if (entry.value() instanceof SingleVariant.Unbaked singleVariant) {
            result.add(new Weighted<>(Either.right(singleVariant), entry.weight()));
          } else {
            return DataResult.error(() -> "Only custom models or single variants are supported");
          }
        }
        return DataResult.success(result);
      });
    return Codec.either(weighted, single.codec()).flatComapMap(
      either -> either.map(
        weightedVariants -> (BlockStateModel.Unbaked) weightedVariants,
        model -> model.map(
          custom -> (BlockStateModel.Unbaked) custom,
          singleVariant -> (BlockStateModel.Unbaked) singleVariant)),
      unbaked -> {
        Either<WeightedVariants.Unbaked, Either<CustomUnbakedBlockStateModel, SingleVariant.Unbaked>> result;
        if (unbaked instanceof CustomUnbakedBlockStateModel custom) {
          result = Either.right(Either.left(custom));
        } else if (unbaked instanceof SingleVariant.Unbaked singleVariant) {
          result = Either.right(Either.right(singleVariant));
        } else if (unbaked instanceof WeightedVariants.Unbaked weightedVariants) {
          result = Either.left(weightedVariants);
        } else {
          return DataResult.error(() -> "Only a custom model or a single variant or a list of variants are supported");
        }
        return DataResult.success(result);
      });
  }

  /** 替换 SimpleModelSelectors.CODEC，让 variants 内部可以使用自定义模型。 */
  public static Codec<BlockStateModelDispatcher.SimpleModelSelectors> simpleModelSelectorsCodec() {
    return ExtraCodecs.nonEmptyMap(Codec.unboundedMap(Codec.STRING, unbakedCodec()))
      .xmap(BlockStateModelDispatcher.SimpleModelSelectors::new,
        BlockStateModelDispatcher.SimpleModelSelectors::models);
  }

  /** 替换 Selector.CODEC，让 multipart 的 apply 可以使用自定义模型。 */
  public static Codec<Selector> selectorCodec() {
    return RecordCodecBuilder.create(instance -> instance.group(
        Condition.CODEC.optionalFieldOf("when").forGetter(Selector::condition),
        unbakedCodec().fieldOf("apply").forGetter(Selector::variant))
      .apply(instance, Selector::new));
  }

  /** 替换 BlockStateModelDispatcher.CODEC，支持顶层自定义定义。 */
  public static Codec<BlockStateModelDispatcher> definitionCodec() {
    Codec<BlockStateModelDispatcher> vanilla = RecordCodecBuilder.<BlockStateModelDispatcher>create(instance -> instance.group(
        BlockStateModelDispatcher.SimpleModelSelectors.CODEC.optionalFieldOf("variants")
          .forGetter(BlockStateModelDispatcher::simpleModels),
        BlockStateModelDispatcher.MultiPartDefinition.CODEC.optionalFieldOf("multipart")
          .forGetter(BlockStateModelDispatcher::multiPart))
      .apply(instance, BlockStateModelDispatcher::new)).validate(dispatcher ->
      dispatcher.simpleModels().isEmpty() && dispatcher.multiPart().isEmpty()
        ? DataResult.error(() -> "Neither 'variants' nor 'multipart' found")
        : DataResult.success(dispatcher));

    Codec<CustomBlockModelDefinition> custom = customDefinitionCodec();
    return Codec.either(custom, vanilla).xmap(
      either -> either.map(definition -> {
        BlockStateModelDispatcher placeholder = new BlockStateModelDispatcher(Optional.empty(), Optional.empty());
        DEFINITIONS.put(placeholder, definition);
        return placeholder;
      }, dispatcher -> dispatcher),
      dispatcher -> {
        CustomBlockModelDefinition definition = DEFINITIONS.get(dispatcher);
        return definition == null ? Either.right(dispatcher) : Either.left(definition);
      });
  }

  private static Codec<CustomBlockModelDefinition> customDefinitionCodec() {
    return new MapCodec<CustomBlockModelDefinition>() {
      @Override
      public <T> Stream<T> keys(DynamicOps<T> ops) {
        return Stream.of(ops.createString("neoforge:definition_type"));
      }

      @Override
      @SuppressWarnings({"unchecked", "rawtypes"})
      public <T> DataResult<CustomBlockModelDefinition> decode(DynamicOps<T> ops, MapLike<T> input) {
        T type = input.get("neoforge:definition_type");
        if (type == null) {
          return DataResult.error(() -> "Missing type");
        }
        Optional<String> text = ops.getStringValue(type).result();
        if (text.isEmpty()) {
          return DataResult.error(() -> "Invalid type");
        }
        Identifier id = Identifier.tryParse(text.get());
        if (id == null) {
          return DataResult.error(() -> "Invalid type id: " + text.get());
        }
        MapCodec<? extends CustomBlockModelDefinition> codec = CustomRegistries.get(
          NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_DISPATCHER_TYPE, id).orElse(null);
        if (codec == null) {
          return DataResult.error(() -> "Unknown blockstate definition type: " + id);
        }
        return ((MapCodec) codec).decode(ops, input);
      }

      @Override
      @SuppressWarnings({"unchecked", "rawtypes"})
      public <T> RecordBuilder<T> encode(CustomBlockModelDefinition input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
        return ((MapCodec) input.codec()).encode(input, ops, prefix);
      }
    }.codec();
  }

  public static CustomBlockModelDefinition definition(BlockStateModelDispatcher dispatcher) {
    return DEFINITIONS.get(dispatcher);
  }

  public static void clearDefinition(BlockStateModelDispatcher dispatcher) {
    DEFINITIONS.remove(dispatcher);
  }
}
