package cn.neoforged.neoforge.client;

import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import cn.neoforged.neoforge.client.gui.PictureInPictureRendererRegistration;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.ArrayList;
import java.util.List;

/** NeoForge 兼容层：客户端钩子集合。 */
public final class ClientHooks {
  private ClientHooks() {
  }

  /** 收集画中画渲染器实例。 */
  public static List<PictureInPictureRenderer<?>> gatherPictureInPictureRenderers(
      List<PictureInPictureRendererRegistration<?>> vanillaRenderers) {
    List<PictureInPictureRenderer<?>> renderers = new ArrayList<>(vanillaRenderers.size());
    for (PictureInPictureRendererRegistration<?> registration : vanillaRenderers) {
      renderers.add(registration.factory().get());
    }
    return renderers;
  }

  /** 注册实体模型层定义（转发到 Fabric 的模型层注册表）。 */
  public static void registerLayerDefinition(net.minecraft.client.model.geom.ModelLayerLocation location,
                                             java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition> supplier) {
    net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(location, supplier::get);
  }

  /** 触发渲染管线注册事件。 */
  public static void registerRenderPipelines(RegisterRenderPipelinesEvent.Registrar registrar) {
    NeoForge.EVENT_BUS.post(new RegisterRenderPipelinesEvent(registrar));
  }

  /** 查询盔甲层贴图，未注册扩展时回退到原版贴图。 */
  public static net.minecraft.resources.Identifier getArmorTexture(net.minecraft.world.item.ItemStack stack,
                                                                  net.minecraft.client.resources.model.EquipmentClientInfo.LayerType type,
                                                                  net.minecraft.client.resources.model.EquipmentClientInfo.Layer layer,
                                                                  net.minecraft.resources.Identifier fallback) {
    net.minecraft.resources.Identifier texture =
      cn.neoforged.neoforge.client.extensions.common.ClientExtensionsManager.item(stack.getItem())
        .getArmorTexture(stack, type, layer, fallback);
    return texture == null ? fallback : texture;
  }
}
