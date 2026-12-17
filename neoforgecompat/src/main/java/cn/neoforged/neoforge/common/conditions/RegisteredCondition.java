package cn.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** NeoForge 兼容层：指定的注册表条目存在时成立。 */
public record RegisteredCondition<T>(ResourceKey<T> registryKey) implements ICondition {
  public static final MapCodec<RegisteredCondition<?>> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
    .group(Identifier.CODEC.optionalFieldOf("registry", Registries.ITEM.identifier())
        .forGetter(condition -> condition.registryKey().registry()),
      Identifier.CODEC.fieldOf("value").forGetter(condition -> condition.registryKey().identifier()))
    .apply(instance, RegisteredCondition::new));

  private RegisteredCondition(Identifier registryType, Identifier registryName) {
    this(ResourceKey.create(ResourceKey.createRegistryKey(registryType), registryName));
  }

  @Override
  public boolean test(IContext context) {
    return context.registries().get(registryKey).map(Holder::isBound).orElse(false);
  }

  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }

  @Override
  public String toString() {
    return "registered[" + registryKey.identifier() + "]";
  }
}
