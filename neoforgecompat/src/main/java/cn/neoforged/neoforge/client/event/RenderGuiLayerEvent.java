package cn.neoforged.neoforge.client.event;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：HUD 图层渲染事件。 */
public abstract class RenderGuiLayerEvent extends Event {
  private final GuiGraphicsExtractor guiGraphics;
  private final Identifier name;

  protected RenderGuiLayerEvent(GuiGraphicsExtractor guiGraphics, Identifier name) {
    this.guiGraphics = guiGraphics;
    this.name = name;
  }

  public GuiGraphicsExtractor getGuiGraphics() {
    return guiGraphics;
  }

  public Identifier getName() {
    return name;
  }

  /** 图层渲染前触发，可取消以跳过该图层。 */
  public static class Pre extends RenderGuiLayerEvent implements ICancellableEvent {
    private boolean canceled;

    public Pre(GuiGraphicsExtractor guiGraphics, Identifier name) {
      super(guiGraphics, name);
    }

    @Override
    public boolean isCanceled() {
      return canceled;
    }

    @Override
    public void setCanceled(boolean canceled) {
      this.canceled = canceled;
    }
  }

  /** 图层渲染后触发。 */
  public static class Post extends RenderGuiLayerEvent {
    public Post(GuiGraphicsExtractor guiGraphics, Identifier name) {
      super(guiGraphics, name);
    }
  }
}
