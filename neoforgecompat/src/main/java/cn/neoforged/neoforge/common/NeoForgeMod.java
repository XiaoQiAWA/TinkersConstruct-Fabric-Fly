package cn.neoforged.neoforge.common;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import cn.neoforged.neoforge.registries.DeferredHolder;
import cn.neoforged.neoforge.registries.DeferredRegister;

/**
 * NeoForge 兼容层：NeoForge 自身注册的内容。
 *
 * <p>目前仅包含 Mantle 使用的游泳速度属性。</p>
 */
public final class NeoForgeMod {
  public static final String MOD_ID = "neoforge";

  private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(net.minecraft.core.registries.Registries.ATTRIBUTE, MOD_ID);
  private static final DeferredHolder<Attribute, RangedAttribute> SWIM_SPEED_ATTRIBUTE = ATTRIBUTES.register("swim_speed",
      () -> (RangedAttribute) new RangedAttribute("attribute.name.neoforge.swim_speed", 1.0, 0.0, 1024.0).setSyncable(true));

  private static final DeferredRegister<net.minecraft.world.item.crafting.display.SlotDisplay.Type<?>> SLOT_DISPLAY_TYPES =
      DeferredRegister.create(net.minecraft.core.registries.Registries.SLOT_DISPLAY, MOD_ID);
  public static final DeferredHolder<net.minecraft.world.item.crafting.display.SlotDisplay.Type<?>,
      net.minecraft.world.item.crafting.display.SlotDisplay.Type<cn.neoforged.neoforge.fluids.crafting.display.FluidSlotDisplay>> FLUID_SLOT_DISPLAY =
      SLOT_DISPLAY_TYPES.register("fluid", () -> new net.minecraft.world.item.crafting.display.SlotDisplay.Type<>(
          cn.neoforged.neoforge.fluids.crafting.display.FluidSlotDisplay.MAP_CODEC,
          cn.neoforged.neoforge.fluids.crafting.display.FluidSlotDisplay.STREAM_CODEC));
  public static final DeferredHolder<net.minecraft.world.item.crafting.display.SlotDisplay.Type<?>,
      net.minecraft.world.item.crafting.display.SlotDisplay.Type<cn.neoforged.neoforge.fluids.crafting.display.FluidStackSlotDisplay>> FLUID_STACK_SLOT_DISPLAY =
      SLOT_DISPLAY_TYPES.register("fluid_stack", () -> new net.minecraft.world.item.crafting.display.SlotDisplay.Type<>(
          cn.neoforged.neoforge.fluids.crafting.display.FluidStackSlotDisplay.MAP_CODEC,
          cn.neoforged.neoforge.fluids.crafting.display.FluidStackSlotDisplay.STREAM_CODEC));

  /**
   * 游泳速度乘数属性。
   *
   * <p>注册表在启动期被冻结，因此这里在注册完成后由 {@link #bind()} 填充。</p>
   */
  public static Holder<Attribute> SWIM_SPEED;

  private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends cn.neoforged.neoforge.common.world.BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
      DeferredRegister.create(cn.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MOD_ID);

  public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends cn.neoforged.neoforge.common.world.BiomeModifier>,
      com.mojang.serialization.MapCodec<cn.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier>> ADD_FEATURES_BIOME_MODIFIER_TYPE =
      BIOME_MODIFIER_SERIALIZERS.register("add_features", () -> com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
          builder -> builder.group(
              net.minecraft.world.level.biome.Biome.LIST_CODEC.fieldOf("biomes").forGetter(cn.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier::biomes),
              net.minecraft.world.level.levelgen.placement.PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(cn.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier::features),
              net.minecraft.world.level.levelgen.GenerationStep.Decoration.CODEC.fieldOf("step").forGetter(cn.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier::step))
              .apply(builder, cn.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier::new)));

  public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends cn.neoforged.neoforge.common.world.BiomeModifier>,
      com.mojang.serialization.MapCodec<cn.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier>> ADD_SPAWNS_BIOME_MODIFIER_TYPE =
      BIOME_MODIFIER_SERIALIZERS.register("add_spawns", () -> com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(
          builder -> builder.group(
              net.minecraft.world.level.biome.Biome.LIST_CODEC.fieldOf("biomes").forGetter(cn.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier::biomes),
              com.mojang.serialization.Codec.either(
                  net.minecraft.util.random.WeightedList.<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData>codec(net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData.CODEC),
                  net.minecraft.util.random.Weighted.<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData>codec(net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData.CODEC)
              ).<net.minecraft.util.random.WeightedList<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData>>xmap(
                  either -> either.map(java.util.function.Function.identity(), net.minecraft.util.random.WeightedList::<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData>of),
                  list -> list.unwrap().size() == 1 ? com.mojang.datafixers.util.Either.right(list.unwrap().get(0)) : com.mojang.datafixers.util.Either.left(list)
              ).fieldOf("spawners").forGetter(cn.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier::spawners))
              .apply(builder, cn.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier::new)));

  private static final DeferredRegister<cn.neoforged.neoforge.common.crafting.IngredientType<?>> INGREDIENT_TYPES =
      DeferredRegister.create(cn.neoforged.neoforge.registries.NeoForgeRegistries.Keys.INGREDIENT_TYPES, MOD_ID);
  public static final DeferredHolder<cn.neoforged.neoforge.common.crafting.IngredientType<?>,
      cn.neoforged.neoforge.common.crafting.IngredientType<cn.neoforged.neoforge.common.crafting.CompoundIngredient>> COMPOUND_INGREDIENT_TYPE =
      INGREDIENT_TYPES.register("compound", () -> new cn.neoforged.neoforge.common.crafting.IngredientType<>(
          cn.neoforged.neoforge.common.crafting.CompoundIngredient.CODEC));
  public static final DeferredHolder<cn.neoforged.neoforge.common.crafting.IngredientType<?>,
      cn.neoforged.neoforge.common.crafting.IngredientType<cn.neoforged.neoforge.common.crafting.DifferenceIngredient>> DIFFERENCE_INGREDIENT_TYPE =
      INGREDIENT_TYPES.register("difference", () -> new cn.neoforged.neoforge.common.crafting.IngredientType<>(
          cn.neoforged.neoforge.common.crafting.DifferenceIngredient.CODEC));
  public static final DeferredHolder<cn.neoforged.neoforge.common.crafting.IngredientType<?>,
      cn.neoforged.neoforge.common.crafting.IngredientType<cn.neoforged.neoforge.common.crafting.IntersectionIngredient>> INTERSECTION_INGREDIENT_TYPE =
      INGREDIENT_TYPES.register("intersection", () -> new cn.neoforged.neoforge.common.crafting.IngredientType<>(
          cn.neoforged.neoforge.common.crafting.IntersectionIngredient.CODEC));

  private static final DeferredRegister<net.minecraft.core.component.predicates.DataComponentPredicate.Type<?>> DATA_COMPONENT_PREDICATE_TYPES =
      DeferredRegister.create(net.minecraft.core.registries.Registries.DATA_COMPONENT_PREDICATE_TYPE, MOD_ID);
  /** 兼容层：让工具能力谓词成为注册表条目，数据生成时 Holder 才能被编码为注册名。 */
  public static final DeferredHolder<net.minecraft.core.component.predicates.DataComponentPredicate.Type<?>,
      net.minecraft.core.component.predicates.DataComponentPredicate.Type<cn.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate>> ITEM_ABILITY_PREDICATE =
      DATA_COMPONENT_PREDICATE_TYPES.register("item_ability",
          () -> cn.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate.TYPE);

  private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> LOOT_CONDITION_TYPES =
      DeferredRegister.create(net.minecraft.core.registries.Registries.LOOT_CONDITION_TYPE, MOD_ID);
  /** 兼容层：战利品表 ID 条件需要作为注册表条目才能被序列化。 */
  public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>,
      com.mojang.serialization.MapCodec<cn.neoforged.neoforge.common.loot.LootTableIdCondition>> LOOT_TABLE_ID_CONDITION =
      LOOT_CONDITION_TYPES.register("loot_table_id",
          () -> cn.neoforged.neoforge.common.loot.LootTableIdCondition.CODEC);

  private static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS =
      DeferredRegister.create(net.minecraft.core.registries.Registries.FLUID, MOD_ID);
  /** 兼容层：牛奶流体（NeoForge 内置，注册名为 {@code minecraft:milk}）。 */
  public static final DeferredHolder<net.minecraft.world.level.material.Fluid, net.minecraft.world.level.material.Fluid> MILK =
      FLUIDS.register(net.minecraft.resources.Identifier.withDefaultNamespace("milk"), cn.neoforged.neoforge.fluids.MilkFluid::new);

  private static final DeferredRegister<net.minecraft.commands.arguments.SerializableArgument.Type<?>> COMMAND_ARGUMENT_TYPES =
      DeferredRegister.create(net.minecraft.core.registries.Registries.COMMAND_ARGUMENT_TYPE, MOD_ID);
  /** 兼容层：{@code neoforge:modid} 命令参数类型；未注册时命令包无法序列化，客户端会直接断线。 */
  public static final DeferredHolder<net.minecraft.commands.arguments.SerializableArgument.Type<?>,
      net.minecraft.commands.arguments.SerializableArgument.Type<cn.neoforged.neoforge.server.command.ModIdArgument>> MODID_COMMAND_ARGUMENT_TYPE =
      COMMAND_ARGUMENT_TYPES.register("modid", () -> cn.neoforged.neoforge.server.command.ModIdArgument.TYPE);

  private NeoForgeMod() {
  }

  /**
   * 兼容层：NeoForge 中牛奶流体默认不注册，需要模组显式启用。
   *
   * <p>兼容层为简化注册流程始终注册牛奶流体，这里只保留调用入口。</p>
   */
  public static void enableMilkFluid() {
  }

  /** 触发属性注册（由注册器在写入前调用）。 */
  public static void init() {
    cn.neoforged.neoforge.common.conditions.Conditions.bootstrap();
    ATTRIBUTES.flush();
    SLOT_DISPLAY_TYPES.flush();
    INGREDIENT_TYPES.flush();
    BIOME_MODIFIER_SERIALIZERS.flush();
    DATA_COMPONENT_PREDICATE_TYPES.flush();
    LOOT_CONDITION_TYPES.flush();
    FLUIDS.flush();
    COMMAND_ARGUMENT_TYPES.flush();
    bind();
  }

  /** 注册完成后解析 Holder。 */
  public static void bind() {
    if (SWIM_SPEED == null) {
      SWIM_SPEED = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(SWIM_SPEED_ATTRIBUTE.get());
    }
  }
}
