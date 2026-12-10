package mekanism.client.render;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

public class MekanismGuiPipelines {

    public static final GuiPipeline GUI_DST_COLOR = GuiPipeline.of(() -> MekanismRenderPipelines.GUI_DST_COLOR);
    public static final GuiPipeline GUI_TEXTURED_DST_COLOR = GuiPipeline.of(() -> MekanismRenderPipelines.GUI_TEXTURED_DST_COLOR);
    public static final GuiPipeline GUI_TRIANGLE_STRIP = GuiPipeline.of(() -> MekanismRenderPipelines.GUI_TRIANGLE_STRIP);

    public static final GuiPipeline LIGHTNING = GuiPipeline.of(() -> RenderPipelines.additiveVisualEffect(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.QUADS, null)));
}