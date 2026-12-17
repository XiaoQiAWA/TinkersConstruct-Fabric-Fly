package cn.neoforged.neoforge.client.particle;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

/**
 * 兼容层：基于贴图的粒子提供器注册。
 *
 * <p>原版把 {@code SpriteParticleRegistration} 与 {@code MutableSpriteSet} 设为包内可见，
 * NeoForge 通过补丁公开了它们；这里用访问加宽实现等价入口。</p>
 */
public final class ParticleProviderHelper {
  private ParticleProviderHelper() {
  }

  /** 与 NeoForge 的 {@code ParticleResources.SpriteParticleRegistration} 等价的函数式接口。 */
  @FunctionalInterface
  public interface SpriteRegistration<T extends ParticleOptions> {
    ParticleProvider<T> create(SpriteSet sprites);
  }

  /** 为需要贴图的粒子创建提供器，并把它登记到粒子贴图集里等待重载绑定。 */
  public static <T extends ParticleOptions> ParticleProvider<T> spriteRegistration(ParticleType<T> type,
                                                                                   SpriteRegistration<T> registration) {
    ParticleResources.MutableSpriteSet spriteSet = new ParticleResources.MutableSpriteSet();
    ParticleResources.SPRITE_SETS.put(ParticleResources.particleTypeKey(type), spriteSet);
    return registration.create(spriteSet);
  }
}
