package mekanism.client.render;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.function.Function;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.RenderPipelines.GuiParameters;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class MekanismRenderType {

    //TODO - 26.4: Test this
    public static final RenderType GUI_SPRITES = RenderType.create("mekanism_gui_sprite", RenderSetup.nonOitBuilder(RenderPipelines.gui(new GuiParameters(GuiRenderPipelineVariant.TEXTURED)))
          .withTexture("Sampler0", AtlasIds.GUI.withPrefix("textures/atlas/").withSuffix(".png"))
          .sortOnUpload()
          .createRenderSetup()
    );

    /// Similar to [RenderTypes#armorCutoutNoCull(Identifier)] but uses our own render pipeline
    public static final RenderType MEKASUIT = RenderType.create("mekanism_mekasuit", RenderSetup.nonOitBuilder(
                MekanismRenderPipelines.mekasuit(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL, null)))
          .withTexture("Sampler0", TextureAtlas.LOCATION_ITEMS)
          .useLightmap()
          .useOverlay()
          //Note: We don't need to do z offset layering as we disable rendering of the body
          //.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .affectsCrumbling()
          .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
          .createRenderSetup()
    );

    /// Similar to [RenderTypes#armorCutoutNoCullGlint(Identifier)] but uses our own render pipeline so that it applies correctly when the armor is tinted
    public static final RenderType MEKASUIT_GLINT = RenderType.create("mekanism_mekasuit_glint", RenderSetup.nonOitBuilder(
                MekanismRenderPipelines.mekasuit(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL_GLINT, null)))
          .withTexture("Sampler0", TextureAtlas.LOCATION_ITEMS)
          .withTexture("GlintSampler", ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR)
          .setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
          .useLightmap()
          .useOverlay()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .affectsCrumbling()
          .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
          .createRenderSetup()
    );

    /// Similar to [RenderTypes#armorCutoutNoCullGlint(Identifier)] but sorts it, and has translucent handling pipelines.
    public static final RenderType ARMOR_TRANSLUCENT_GLINT = RenderType.create("mekanism_armor_translucent_glint", RenderSetup.builder(
                stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(MekanismRenderPipelines.ARMOR_TRANSLUCENT_GLINT, stage)))
          .withTexture("Sampler0", TextureAtlas.LOCATION_ITEMS)
          .withTexture("GlintSampler", ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR)
          .setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
          .useLightmap()
          .useOverlay()
          .affectsCrumbling()
          .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .sortOnUpload()
          .createRenderSetup()
    );

    public static final Function<Identifier, RenderType> SPS = Util.memoize(resourceLocation -> RenderType.create("mekanism_sps", RenderSetup.builder(
                stage -> MekanismRenderPipelines.sps(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.QUADS, stage)))
          .withTexture("Sampler0", resourceLocation)
          .sortOnUpload()
          .createRenderSetup()
    ));
}