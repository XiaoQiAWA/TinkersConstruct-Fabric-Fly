package cn.neoforged.neoforge.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** HUD 图层事件的共享触发工具，供多个客户端 Mixin 复用。 */
public final class HudLayerCompat {
  private HudLayerCompat() {
  }

  /** 触发图层绘制前事件，返回是否应跳过该图层。 */
  public static boolean firePre(GuiGraphicsExtractor graphics, Identifier name) {
    RenderGuiLayerEvent.Pre event = new RenderGuiLayerEvent.Pre(graphics, name);
    NeoForgeRegistrationBridge.post(event);
    return event.isCanceled();
  }

  /** 触发图层绘制后事件。 */
  public static void firePost(GuiGraphicsExtractor graphics, Identifier name) {
    NeoForgeRegistrationBridge.post(new RenderGuiLayerEvent.Post(graphics, name));
  }
}
