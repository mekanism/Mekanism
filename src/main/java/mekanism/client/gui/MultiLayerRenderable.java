package mekanism.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;

public interface MultiLayerRenderable extends Renderable {

    void extractWidgetRenderStateAfterItems(GuiGraphicsExtractor graphics);

    @OverrideOnly
    boolean hasRenderingAboveItems();
}