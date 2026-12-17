package cn.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：物品展示框渲染内部物品前的事件，可取消以跳过原版渲染。 */
public class RenderItemInFrameEvent extends Event implements ICancellableEvent {
  private final ItemFrameRenderState renderState;
  private final ItemFrameRenderer<?> renderer;
  private final PoseStack poseStack;
  private final SubmitNodeCollector collector;

  public RenderItemInFrameEvent(ItemFrameRenderState renderState, ItemFrameRenderer<?> renderer,
                                PoseStack poseStack, SubmitNodeCollector collector) {
    this.renderState = renderState;
    this.renderer = renderer;
    this.poseStack = poseStack;
    this.collector = collector;
  }

  public ItemFrameRenderState getRenderState() {
    return renderState;
  }

  public ItemFrameRenderer<?> getRenderer() {
    return renderer;
  }

  public PoseStack getPoseStack() {
    return poseStack;
  }

  public SubmitNodeCollector getCollector() {
    return collector;
  }
}
