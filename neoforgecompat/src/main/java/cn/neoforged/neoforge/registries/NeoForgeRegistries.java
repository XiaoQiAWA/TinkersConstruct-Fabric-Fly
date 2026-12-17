package cn.neoforged.neoforge.registries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import cn.neoforged.neoforge.attachment.AttachmentType;
import cn.neoforged.neoforge.common.conditions.ICondition;
import cn.neoforged.neoforge.common.world.BiomeModifier;

/** NeoForge 兼容层：NeoForge 自定义注册表键与访问器。 */
public final class NeoForgeRegistries {
  private NeoForgeRegistries() {
  }

  public static final class Keys {
    public static final ResourceKey<Registry<MapCodec<? extends ICondition>>> CONDITION_CODECS =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "condition_codecs"));
    public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "biome_modifiers"));
    public static final ResourceKey<Registry<MapCodec<? extends BiomeModifier>>> BIOME_MODIFIER_SERIALIZERS =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "biome_modifier_serializers"));
    public static final ResourceKey<Registry<net.minecraft.network.syncher.EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "entity_data_serializers"));
    public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "attachment_types"));
    public static final ResourceKey<Registry<cn.neoforged.neoforge.common.crafting.IngredientType<?>>> INGREDIENT_TYPES =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "ingredient_types"));
    public static final ResourceKey<Registry<cn.neoforged.neoforge.fluids.crafting.FluidIngredientType<?>>> FLUID_INGREDIENT_TYPES =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "fluid_ingredient_types"));
    public static final ResourceKey<Registry<com.mojang.serialization.MapCodec<? extends cn.neoforged.neoforge.common.loot.IGlobalLootModifier>>> GLOBAL_LOOT_MODIFIER_SERIALIZERS =
      ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", "global_loot_modifier_serializers"));

    private Keys() {
    }
  }

  /** 从自定义注册表获取值。 */
  public static <T> T getValue(ResourceKey<? extends Registry<T>> key, Identifier id) {
    return CustomRegistries.<T>get(key, id).orElse(null);
  }
}
