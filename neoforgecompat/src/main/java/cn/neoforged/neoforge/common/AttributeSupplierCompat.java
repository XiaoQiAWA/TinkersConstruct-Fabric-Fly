package cn.neoforged.neoforge.common;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import cn.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * NeoForge 兼容层：为实体的默认属性表追加属性。
 *
 * <p>NeoForge 在 {@code EntityAttributeModificationEvent} 之后重建默认属性提供器；
 * Fabric 没有该钩子，由 mixin 在 {@code DefaultAttributes.getSupplier} 中调用这里合并。</p>
 */
public final class AttributeSupplierCompat {
  private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("neoforgecompat");
  /** 缓存合并结果，事件在首次查询前已经冻结，因此每个实体类型只需要合并一次 */
  private static final Map<EntityType<? extends LivingEntity>, AttributeSupplier> CACHE = new HashMap<>();
  private static int loggedQueries;

  private AttributeSupplierCompat() {}

  /**
   * 合并附加属性并缓存。
   *
   * @param type 实体类型
   * @param base 原版默认属性表
   * @return 合并后的属性表，没有附加属性时返回原表
   */
  public static AttributeSupplier get(EntityType<? extends LivingEntity> type, AttributeSupplier base) {
    // 属性表一旦被实体查询就无法再追加，这里兜底确保修改事件已经广播
    cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.ensureEntityAttributesPosted();
    Map<Attribute, Double> extra = EntityAttributeModificationEvent.getExtra(type);
    if (loggedQueries < 8) {
      loggedQueries++;
      LOGGER.info("[neocompat] supplier {}: extras={} base={}", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type),
        extra.size(), base.instances.size());
    }
    if (extra.isEmpty()) {
      // 不缓存没有附加属性的结果，避免事件注册晚于首次查询时永久丢失
      return base;
    }
    return CACHE.computeIfAbsent(type, key -> withExtra(base, extra));
  }

  private static AttributeSupplier withExtra(AttributeSupplier base, Map<Attribute, Double> extra) {
    if (extra.isEmpty()) {
      return base;
    }
    Map<Holder<Attribute>, AttributeInstance> instances = new HashMap<>(base.instances);
    extra.forEach((attribute, value) -> {
      Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
      AttributeInstance instance = new AttributeInstance(holder, ignored -> {});
      instance.setBaseValue(value);
      instances.put(holder, instance);
    });
    return new AttributeSupplier(instances);
  }
}
