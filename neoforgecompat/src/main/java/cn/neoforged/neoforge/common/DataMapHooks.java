package cn.neoforged.neoforge.common;

import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.item.component.BlockTransformers;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * NeoForge 兼容层：数据包数据表钩子。
 *
 * <p>兼容层暂不支持数据表（data maps），因此这里只返回原始条目，
 * 保证调用方逻辑可用。</p>
 */
public class DataMapHooks {
  private static final Map<Object, Object> EMPTY = Collections.emptyMap();

  /**
   * {@return 给定方块转换器组件的全部规则（含数据表追加的规则）}
   */
  public static Iterable<BlockTransformer.BlockTransformData> getAllTransformers(Holder<BlockTransformer> component) {
    return component.value().transforms();
  }

  @ApiStatus.Internal
  public static Iterable<BlockTransformer.BlockTransformData> appendDatamapTransformers(
      Holder<BlockTransformer> component, Iterable<BlockTransformer.BlockTransformData> toolTransformers) {
    return toolTransformers;
  }

  private DataMapHooks() {
  }
}
