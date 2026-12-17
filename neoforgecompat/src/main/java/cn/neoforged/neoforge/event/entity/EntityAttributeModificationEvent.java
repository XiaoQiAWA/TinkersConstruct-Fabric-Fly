package cn.neoforged.neoforge.event.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import cn.neoforged.bus.api.Event;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * NeoForge 兼容层：向已有实体类型追加属性。
 *
 * <p>Fabric 没有对应的钩子，这里收集结果并在首次查询属性时合并（见 mantle.mixins.json 中的
 * {@code DefaultAttributesMixin}）。</p>
 */
public class EntityAttributeModificationEvent extends Event {
  /** 收集到的附加属性：实体类型 -> (属性 -> 默认值) */
  private static final Map<EntityType<? extends LivingEntity>, Map<Attribute, Double>> EXTRA = new LinkedHashMap<>();
  private static boolean frozen;

  private final List<EntityType<? extends LivingEntity>> entityTypes;

  public EntityAttributeModificationEvent() {
    List<EntityType<? extends LivingEntity>> types = new ArrayList<>();
    for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
      if (DefaultAttributes.hasSupplier(type)) {
        @SuppressWarnings("unchecked")
        EntityType<? extends LivingEntity> living = (EntityType<? extends LivingEntity>) type;
        types.add(living);
      }
    }
    this.entityTypes = List.copyOf(types);
  }

  public void add(EntityType<? extends LivingEntity> entityType, Supplier<? extends Attribute> attribute, double value) {
    if (frozen) {
      throw new IllegalStateException("Cannot modify entity attributes after they were queried");
    }
    EXTRA.computeIfAbsent(entityType, type -> new LinkedHashMap<>()).put(attribute.get(), value);
  }

  public void add(EntityType<? extends LivingEntity> entityType, Supplier<? extends Attribute> attribute) {
    add(entityType, attribute, attribute.get().getDefaultValue());
  }

  public boolean has(EntityType<? extends LivingEntity> entityType, Supplier<? extends Attribute> attribute) {
    AttributeSupplier supplier = DefaultAttributes.getSupplier(entityType);
    return supplier != null && supplier.hasAttribute(BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute.get()));
  }

  public List<EntityType<? extends LivingEntity>> getTypes() {
    return entityTypes;
  }

  /** 冻结附加属性表，之后不再允许修改。 */
  public static void freeze() {
    frozen = true;
  }

  /** @return 给定实体类型的附加属性（可能为空） */
  public static Map<Attribute, Double> getExtra(EntityType<? extends LivingEntity> type) {
    return EXTRA.getOrDefault(type, Map.of());
  }

  /** @return 已登记附加属性的实体类型数量（诊断用） */
  public static int extraTypeCount() {
    return EXTRA.size();
  }
}
