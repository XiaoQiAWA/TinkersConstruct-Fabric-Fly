package cn.neoforged.neoforge.client.event;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.ShaderManager;
import cn.neoforged.bus.api.Event;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * NeoForge 兼容层：渲染管线注册事件。
 *
 * <p>Fabric 没有预编译管线注册流程，这里保留 API 供模组注册，
 * 实际管线在首次使用时惰性创建。</p>
 */
public class RegisterRenderPipelinesEvent extends Event {
  private final Registrar registrar;

  public RegisterRenderPipelinesEvent(Registrar registrar) {
    this.registrar = registrar;
  }

  public void registerDynamicPipelines(DynamicPipelineFactory factory) {
    registrar.registerDynamic(factory);
  }

  @FunctionalInterface
  public interface DynamicPipelineFactory {
    void createPipelines(DynamicPipelineRegistrar registrar, ShaderManager.PipelineCompilationContext context);
  }

  public interface DynamicPipelineRegistrar {
    void register(RenderPipeline pipeline, Object... renderPassLayouts);

    void registerVariant(Object variant, Function<OitStage, RenderPipeline> pipelineSupplier);

    void registerOit(Function<OitStage, RenderPipeline> pipelineSupplier);
  }

  public interface Registrar {
    void registerDynamic(DynamicPipelineFactory factory);
  }
}
