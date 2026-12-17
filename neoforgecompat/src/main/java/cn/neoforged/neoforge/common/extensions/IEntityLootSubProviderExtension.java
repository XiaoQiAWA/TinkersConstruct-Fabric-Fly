package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

import java.util.stream.Stream;

/**
 * NeoForge 兼容层：实体战利品表数据生成只校验模组自己的实体。
 *
 * <p>原版 {@code EntityLootSubProvider.run()} 会要求所有已注册实体都有战利品表，
 * NeoForge 通过该扩展把校验范围缩小到 {@link #getKnownEntityTypes()}。</p>
 */
public interface IEntityLootSubProviderExtension {
  /**
   * 默认只校验原版实体。
   *
   * <p>Fabric 的数据生成会先跑原版战利品表提供器，而原版提供器只包含原版内容；
   * 若默认校验全部实体，任何新增实体的模组都会导致原版提供器失败。</p>
   */
  default Stream<EntityType<?>> getKnownEntityTypes() {
    return BuiltInRegistries.ENTITY_TYPE.stream()
      .filter(type -> "minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace()));
  }
}
