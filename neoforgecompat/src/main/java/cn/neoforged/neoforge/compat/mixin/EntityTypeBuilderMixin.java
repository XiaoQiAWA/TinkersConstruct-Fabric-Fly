package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import cn.neoforged.neoforge.common.extensions.IEntityTypeBuilderExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * 兼容层：为 {@link EntityType.Builder} 补上 NeoForge 的追踪范围/速度同步设置方法。
 *
 * <p>原版把这些设置保留在私有字段里，NeoForge 提供了链式方法。</p>
 */
@Mixin(EntityType.Builder.class)
public abstract class EntityTypeBuilderMixin implements IEntityTypeBuilderExtension<Entity> {
  @Shadow
  private int clientTrackingRange;

  @Shadow
  private int updateInterval;

  @Override
  public EntityType.Builder<Entity> setTrackingRange(int range) {
    this.clientTrackingRange = range;
    return (EntityType.Builder<Entity>) (Object) this;
  }

  @Override
  public EntityType.Builder<Entity> setShouldReceiveVelocityUpdates(boolean value) {
    this.updateInterval = value ? 3 : Integer.MAX_VALUE;
    return (EntityType.Builder<Entity>) (Object) this;
  }

  @Override
  public EntityType.Builder<Entity> setUpdateInterval(int interval) {
    this.updateInterval = interval;
    return (EntityType.Builder<Entity>) (Object) this;
  }
}
