package slimeknights.mantle.client.render;

import cn.neoforged.api.distmarker.Dist;
import cn.neoforged.bus.api.SubscribeEvent;
import cn.neoforged.fml.common.EventBusSubscriber;
import cn.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import slimeknights.mantle.Mantle;

/** Handles any custom shaders registered by Mantle. */
@EventBusSubscriber(modid = Mantle.modId, value = Dist.CLIENT)
public final class MantleShaders {
  private MantleShaders() {}

  /** Registers the custom render pipelines used by Mantle. */
  @SubscribeEvent
  static void registerPipelines(RegisterRenderPipelinesEvent event) {
    event.registerDynamicPipelines((registrar, context) -> registrar.registerOit(MantleRenderTypes::fullbrightPipeline));
  }
}
