package cn.neoforged.neoforge.compat;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.variant.RenderPipelineVariant;
import cn.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 兼容层：渲染管线注册管理器（移植自 NeoForge 的 {@code RenderPipelineManager}）。
 *
 * <p>NeoForge 在着色器预编译时把模组注册的管线追加到编译列表。Fabric 没有这一步，
 * 因此这里收集 {@code RegisterRenderPipelinesEvent} 的动态管线工厂，并在原版
 * {@code RenderPipelines.dynamicPipelinesToPrecompile} 返回前把它们的编译键追加进去。</p>
 */
public final class RenderPipelineManagerCompat {
  private static final List<RegisterRenderPipelinesEvent.DynamicPipelineFactory> DYNAMIC_PIPELINES = new ArrayList<>();
  private static final OitStage[] OIT_STAGES = OitStage.values();

  private RenderPipelineManagerCompat() {
  }

  /** 在客户端初始化阶段触发渲染管线注册事件，收集动态管线工厂。 */
  public static void init() {
    RegisterRenderPipelinesEvent.Registrar registrar = new RegisterRenderPipelinesEvent.Registrar() {
      @Override
      public void registerDynamic(RegisterRenderPipelinesEvent.DynamicPipelineFactory factory) {
        DYNAMIC_PIPELINES.add(factory);
      }
    };
    NeoForgeRegistrationBridge.post(new RegisterRenderPipelinesEvent(registrar));
  }

  /** 把已注册的动态管线追加到给定预编译列表。 */
  public static void appendDynamicPipelines(List<PipelineCache.Key> out, ShaderManager.PipelineCompilationContext context) {
    RegisterRenderPipelinesEvent.DynamicPipelineRegistrar registrar = new DynamicPipelineRegistrarImpl(out, context);
    for (RegisterRenderPipelinesEvent.DynamicPipelineFactory factory : DYNAMIC_PIPELINES) {
      factory.createPipelines(registrar, context);
    }
  }

  private record DynamicPipelineRegistrarImpl(List<PipelineCache.Key> out, ShaderManager.PipelineCompilationContext context)
      implements RegisterRenderPipelinesEvent.DynamicPipelineRegistrar {
    @Override
    public void register(RenderPipeline pipeline, Object... renderPassLayouts) {
      if (renderPassLayouts.length == 0) {
        out.add(new PipelineCache.Key(pipeline, RenderPassLayouts.COLOR_DEPTH.subpass(0)));
        return;
      }
      for (Object layout : renderPassLayouts) {
        if (layout instanceof RenderPassLayout passLayout) {
          out.add(new PipelineCache.Key(pipeline, passLayout.subpass(0)));
        } else if (layout instanceof RenderPassLayout.Subpass subpass) {
          out.add(new PipelineCache.Key(pipeline, subpass));
        }
      }
    }

    @Override
    public void registerVariant(Object variant, Function<OitStage, RenderPipeline> pipelineSupplier) {
      if (variant instanceof RenderPipelineVariant pipelineVariant && pipelineVariant.supportsOit()) {
        registerOit(pipelineSupplier);
      } else {
        register(pipelineSupplier.apply(null), RenderPassLayouts.COLOR_DEPTH);
      }
    }

    @Override
    public void registerOit(Function<OitStage, RenderPipeline> pipelineSupplier) {
      if (context.options().improvedTransparency) {
        for (OitStage stage : OIT_STAGES) {
          out.add(new PipelineCache.Key(pipelineSupplier.apply(stage), stage.subpass()));
        }
      }
    }
  }
}
