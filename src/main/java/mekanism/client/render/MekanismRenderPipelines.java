package mekanism.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.Locale;
import mekanism.common.Mekanism;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.RenderPipelines.EntityParameters;
import net.minecraft.client.renderer.pipeline.RenderPipelines.GuiParameters;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid = Mekanism.MODID, value = Dist.CLIENT)
public class MekanismRenderPipelines {

    private static final BlendFunction DST_FUNCTION = new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ZERO);

    public static final RenderPipeline GUI_DST_COLOR = guiDstColor(false);
    public static final RenderPipeline GUI_TEXTURED_DST_COLOR = guiDstColor(true);

    private static RenderPipeline guiDstColor(boolean textured) {
        Identifier name = Mekanism.rl("gui_dst_color");
        if (textured) {
            name = name.withSuffix("_textured");
        }
        return RenderPipelines.dynamicPipeline(textured, name, parameters -> {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                  .withColorTargetState(new ColorTargetState(DST_FUNCTION))
                  .withPrimitiveTopology(PrimitiveTopology.QUADS);
            Identifier identifier = Mekanism.rl("gui_dst_color");
            if (parameters != null && parameters) {
                identifier = identifier.withSuffix("_textured");
                builder.withVertexShader("core/position_tex_color")
                      .withFragmentShader("core/position_tex_color")
                      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR);
            } else {
                builder.withVertexShader("core/gui").withFragmentShader("core/gui").withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR);
            }
            return RenderPipelines.finishDynamicPipeline(builder, identifier, false, null, null);
        });
    }

    /// Like [RenderPipelines#gui(GuiParameters)] but with TriangleStrip topology
    public static final RenderPipeline GUI_TRIANGLE_STRIP = RenderPipelines.dynamicPipeline(GuiRenderPipelineVariant.DEFAULT, Mekanism.rl("gui_triangle_strip"), variant -> {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
              .withBindGroupLayout(BindGroupLayouts.PROJECTION)
              .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
              .withColorTargetState(variant.colorTargetState())
              .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP);
        if (variant.isTextured()) {
            builder.withVertexShader("core/position_tex_color")
                  .withFragmentShader("core/position_tex_color")
                  .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                  .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR);
        } else {
            builder.withVertexShader("core/gui").withFragmentShader("core/gui").withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR);
        }
        return RenderPipelines.finishDynamicPipeline(builder, Mekanism.rl("gui_triangle_strip"), false, null, null);
    });

    /// Based on [RenderPipelines#entity(EntityParameters)]
    public static RenderPipeline mekasuit(RenderPipelines.EntityParameters params) {
        return RenderPipelines.dynamicPipeline(params, Mekanism.rl("mekasuit"), parameters -> {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                  .withBindGroupLayout(BindGroupLayouts.FOG)
                  //Replace entity shaders with mekasuit
                  .withVertexShader(Mekanism.rl("core/mekasuit"))
                  .withFragmentShader(Mekanism.rl("core/mekasuit"))
                  .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                  .withPrimitiveTopology(PrimitiveTopology.QUADS)
                  .withBindGroupLayout(BindGroupLayouts.SAMPLER0);
            switch (parameters.variant().lighting()) {
                case NONE:
                    builder.withShaderDefine("NO_CARDINAL_LIGHTING");
                    break;
                case DEFAULT:
                    builder.withBindGroupLayout(BindGroupLayouts.LIGHTING);
                    break;
                case PER_FACE:
                    builder.withBindGroupLayout(BindGroupLayouts.LIGHTING).withShaderDefine("PER_FACE_LIGHTING");
            }
            if (parameters.variant().hasAlphaCutout()) {
                builder.withShaderDefine("ALPHA_CUTOUT", 0.1F);
            }
            if (!parameters.variant().hasBackFaceCulling()) {
                builder.withCull(false);
            }
            if (parameters.variant().hasGlint()) {
                builder.withSnippet(RenderPipelines.GLINT_SNIPPET);
            }
            if (parameters.variant().applyTextureMatrix()) {
                builder.withShaderDefine("APPLY_TEXTURE_MATRIX");
            }
            if (parameters.variant().dissolve()) {
                builder.withShaderDefine("DISSOLVE").withBindGroupLayout(BindGroupLayouts.DISSOLVE_MASK_SAMPLER);
            }
            return RenderPipelines.finishDynamicPipeline(
                  builder,
                  Mekanism.rl("mekasuit"),
                  parameters.variant().supportsOit(),
                  parameters.oitStage(),
                  nonOitBuilder -> nonOitBuilder.withColorTargetState(parameters.variant().nonOitColorTargetState())
                        .withDepthStencilState(parameters.variant().nonOitDepthStencilState()),
                  oitBuilder -> {
                      if (parameters.variant().additive()) {
                          oitBuilder.withShaderDefine("OIT_ADDITIVE");
                      }
                  },
                  null,
                  colorOutputBuilder -> {
                      if (parameters.variant().hasOverlay()) {
                          colorOutputBuilder.withBindGroupLayout(BindGroupLayouts.SAMPLER1);
                      } else {
                          colorOutputBuilder.withShaderDefine("NO_OVERLAY");
                      }

                      if (parameters.variant().isEmissive()) {
                          colorOutputBuilder.withShaderDefine("EMISSIVE");
                      } else {
                          colorOutputBuilder.withBindGroupLayout(BindGroupLayouts.SAMPLER2);
                      }
                  },
                  parameters.variant().name()
            );
        });
    }

    /// Based on [EntityRenderPipelineVariant#TRANSLUCENT] but with glint set to true
    public static final EntityRenderPipelineVariant ARMOR_TRANSLUCENT_GLINT = new EntityRenderPipelineVariant(
          Mekanism.MODID + "_armor_translucent_glint",
          new ColorTargetState(BlendFunction.TRANSLUCENT),
          DepthStencilState.DEFAULT,
          EntityRenderPipelineVariant.Lighting.PER_FACE,
          true,
          true,
          true,
          false,
          //Mark that we have glint
          true,
          false,
          false,
          false,
          false
    );

    /// Based off of [RenderPipelines#additiveVisualEffect(net.minecraft.client.renderer.pipeline.RenderPipelines.AdditiveVisualEffectParameters)]
    public static RenderPipeline sps(RenderPipelines.AdditiveVisualEffectParameters params) {
        return RenderPipelines.dynamicPipeline(params, Mekanism.rl("sps"), parameters -> {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                  //Use the sps shader
                  .withVertexShader(Mekanism.rl("core/sps"))
                  .withFragmentShader(Mekanism.rl("core/sps"))
                  //Add support for textures by adding the bind group layout
                  .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                  //Use position tex color instead of just position color
                  .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                  .withPrimitiveTopology(parameters.primitiveTopology())
                  .withDepthStencilState(DepthStencilState.DEFAULT);
            return RenderPipelines.finishDynamicPipeline(
                  builder,
                  Mekanism.rl("sps"),
                  true,
                  parameters.oitStage(),
                  //TODO - 26.4: Should this use LIGHTNING or TRANSLUCENT? I think it used to use translucent?
                  nonOitBuilder -> nonOitBuilder.withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)),
                  oitBuilder -> oitBuilder.withShaderDefine("OIT_ADDITIVE"),
                  null,
                  "_" + parameters.primitiveTopology().name().toLowerCase(Locale.ROOT)
            );
        });
    }


    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerDynamicPipelines((registrar, context) -> {
            //TODO - 26.4: Figure out the passes
            registrar.register(GUI_DST_COLOR, RenderPassLayouts.COLOR_DEPTH, RenderPassLayouts.COLOR_ONLY);
            registrar.register(GUI_TEXTURED_DST_COLOR, RenderPassLayouts.COLOR_DEPTH, RenderPassLayouts.COLOR_ONLY);
            registrar.register(GUI_TRIANGLE_STRIP, RenderPassLayouts.COLOR_DEPTH, RenderPassLayouts.COLOR_ONLY);

            registrar.registerVariant(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL, stage -> mekasuit(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL, stage)));
            registrar.registerVariant(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL_GLINT, stage -> mekasuit(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL_GLINT, stage)));

            registrar.registerVariant(ARMOR_TRANSLUCENT_GLINT, state -> RenderPipelines.entity(new EntityParameters(ARMOR_TRANSLUCENT_GLINT, state)));

            registrar.registerOit(stage -> sps(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.QUADS, stage)));
        });
    }
}