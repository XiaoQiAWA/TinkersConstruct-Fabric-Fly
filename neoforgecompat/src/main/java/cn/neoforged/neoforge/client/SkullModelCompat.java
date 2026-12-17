package cn.neoforged.neoforge.client;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.world.level.block.SkullBlock;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * NeoForge 兼容层：保存 {@code EntityRenderersEvent.CreateSkullModels} 注册的自定义头颅模型。
 *
 * <p>原版 {@code SkullBlockRenderer.createModel} 只处理原版头颅类型，兼容层通过 Mixin
 * 在方法头部查询这里的工厂，从而支持模组头颅。</p>
 */
public final class SkullModelCompat {
  private static final Map<SkullBlock.Type, Function<EntityModelSet, SkullModelBase>> MODELS = new ConcurrentHashMap<>();

  private SkullModelCompat() {
  }

  /** 事件注册用的模型工厂表。 */
  public static Map<SkullBlock.Type, Function<EntityModelSet, SkullModelBase>> models() {
    return MODELS;
  }

  /** 按类型创建自定义头颅模型，未注册时返回 {@code null}。 */
  @Nullable
  public static SkullModelBase create(SkullBlock.Type type, EntityModelSet modelSet) {
    Function<EntityModelSet, SkullModelBase> factory = MODELS.get(type);
    return factory == null ? null : factory.apply(modelSet);
  }
}
