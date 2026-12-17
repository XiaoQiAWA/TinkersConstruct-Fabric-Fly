package cn.neoforged.neoforge.common.conditions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

import java.util.Collection;
import java.util.List;

/** NeoForge 兼容层：数据包条件。 */
public interface ICondition {
  Codec<ICondition> CODEC = Conditions.CODEC;
  Codec<List<ICondition>> LIST_CODEC = CODEC.listOf();

  static void writeConditions(HolderLookup.Provider registries, JsonObject jsonObject, ICondition... conditions) {
    writeConditions(registries, jsonObject, List.of(conditions));
  }

  static void writeConditions(HolderLookup.Provider registries, JsonObject jsonObject, List<ICondition> conditions) {
    writeConditions(com.mojang.serialization.JsonOps.INSTANCE, jsonObject, conditions);
  }

  static void writeConditions(DynamicOps<JsonElement> jsonOps, JsonObject jsonObject, List<ICondition> conditions) {
    if (!conditions.isEmpty()) {
      JsonElement serialized = LIST_CODEC.encodeStart(jsonOps, conditions)
        .getOrThrow(error -> new RuntimeException("Failed to serialize conditions: " + error));
      jsonObject.add(ConditionalOps.DEFAULT_CONDITIONS_KEY, serialized);
    }
  }

  boolean test(IContext context);

  MapCodec<? extends ICondition> codec();

  /** 条件求值上下文。 */
  interface IContext {
    IContext EMPTY = new IContext() {
      @Override
      public <T> boolean isTagLoaded(TagKey<T> key) {
        return false;
      }
    };

    IContext TAGS_INVALID = new IContext() {
      @Override
      public <T> boolean isTagLoaded(TagKey<T> key) {
        throw new UnsupportedOperationException("Usage of tag-based conditions is not permitted in this context!");
      }

      @Override
      public <T> Collection<Holder<T>> getTag(TagKey<T> key) {
        throw new UnsupportedOperationException("Usage of tag-based conditions is not permitted in this context!");
      }
    };

    <T> boolean isTagLoaded(TagKey<T> key);

    default <T> Collection<Holder<T>> getTag(TagKey<T> key) {
      return List.of();
    }

    default HolderGetter.Provider registries() {
      return RegistryAccess.EMPTY;
    }

    default FeatureFlagSet enabledFeatures() {
      return FeatureFlags.VANILLA_SET;
    }
  }
}
