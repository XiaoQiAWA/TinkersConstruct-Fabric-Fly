package slimeknights.mantle.client.render;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

/**
 * Class for render types defined by Mantle
 */
public final class MantleRenderTypes {
  private MantleRenderTypes() {}

  public static final RenderType ENTITY_CUTOUT_NO_CULL = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS, true);
  public static final RenderType ENTITY_TRANSLUCENT_NO_CULL = net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS, true);
  /** @deprecated choose the native render type using FluidRenderer.getRenderType. */
  @Deprecated
  public static final RenderType FLUID = ENTITY_TRANSLUCENT_NO_CULL;

  /** Render type used for the structure renderer. */
  public static final RenderPipeline TRANSLUCENT_FULLBRIGHT_PIPELINE = createFullbrightPipeline(null);

  private static final Map<OitStage,RenderPipeline> FULLBRIGHT_OIT = new EnumMap<>(OitStage.class);

  static {
    for (OitStage stage : OitStage.values()) {
      FULLBRIGHT_OIT.put(stage, createFullbrightPipeline(stage));
    }
  }

  static RenderPipeline fullbrightPipeline(@Nullable OitStage stage) {
    return stage == null ? TRANSLUCENT_FULLBRIGHT_PIPELINE : FULLBRIGHT_OIT.get(stage);
  }

  private static RenderPipeline createFullbrightPipeline(@Nullable OitStage stage) {
    RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
      .withBindGroupLayout(BindGroupLayouts.FOG)
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withVertexBinding(0, DefaultVertexFormat.BLOCK)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withVertexShader(Mantle.getResource("core/block_fullbright"))
      .withFragmentShader("core/block")
      .withShaderDefine("ALPHA_CUTOUT", 0.01f);
    // 26.4 的 finishDynamicPipeline 会用 "pipeline/" + name 拼出纹理路径，
    // 因此这里只能传纯路径，带命名空间的 "mantle:xxx" 会因冒号非法而抛 IdentifierException。
    String pipelineName = "mantle/translucent_fullbright"
      + (stage == null ? "" : "/" + stage.name().toLowerCase(java.util.Locale.ROOT));
    return RenderPipelines.finishDynamicPipeline(builder, pipelineName, true, stage,
      pipeline -> pipeline.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withDepthStencilState(DepthStencilState.DEFAULT),
      null, null, pipeline -> pipeline.withBindGroupLayout(BindGroupLayouts.SAMPLER2), null);
  }

  public static final RenderType TRANSLUCENT_FULLBRIGHT = RenderType.create(
    Mantle.modId + ":translucent_fullbright",
    RenderSetup.builder(MantleRenderTypes::fullbrightPipeline)
      .withTexture(
        "Sampler0",
        TextureAtlas.LOCATION_BLOCKS,
        () -> RenderSystem.getSamplerCache().getSampler(
          AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE,
          FilterMode.LINEAR, FilterMode.NEAREST, true))
      .useLightmap()
      .sortOnUpload()
      .affectsCrumbling()
      .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
      .createRenderSetup());
}
