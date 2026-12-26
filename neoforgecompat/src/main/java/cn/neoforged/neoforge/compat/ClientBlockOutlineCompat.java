package cn.neoforged.neoforge.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import cn.neoforged.neoforge.client.CustomBlockOutlineRenderer;

import java.util.List;

/**
 * 兼容层：把 {@code ExtractBlockOutlineRenderStateEvent} 收集的自定义轮廓渲染器绑定到对应的渲染状态。
 *
 * <p>原版的 {@link BlockOutlineRenderState} 没有扩展字段，这里按帧记录当前被提取的轮廓状态。</p>
 */
public final class ClientBlockOutlineCompat {
  private static BlockOutlineRenderState currentState;
  private static List<CustomBlockOutlineRenderer> currentRenderers = List.of();

  private ClientBlockOutlineCompat() {
  }

  /** 每次提取方块轮廓前清空上一帧的自定义渲染器。 */
  public static void reset() {
    currentState = null;
    currentRenderers = List.of();
  }

  /** 将事件收集到的自定义渲染器关联到本次提取生成的渲染状态。 */
  public static void attach(BlockOutlineRenderState state, List<CustomBlockOutlineRenderer> renderers) {
    currentState = state;
    currentRenderers = renderers.isEmpty() ? List.of() : List.copyOf(renderers);
  }

  /**
   * 调用关联到该轮廓状态的自定义渲染器。
   *
   * @return {@code true} 表示抑制原版轮廓渲染
   */
  public static boolean renderCustom(BlockOutlineRenderState state, SubmitNodeCollector collector, PoseStack poseStack,
                                     LevelRenderState levelRenderState) {
    if (state != currentState || currentRenderers.isEmpty()) {
      return false;
    }
    boolean cancel = false;
    for (CustomBlockOutlineRenderer renderer : currentRenderers) {
      cancel |= renderer.render(state, collector, poseStack, levelRenderState);
    }
    return cancel;
  }
}
