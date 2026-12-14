package mekanism.generators.client.gui.element;

import java.util.function.BooleanSupplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiTexturedElement;
import mekanism.generators.common.MekanismGenerators;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public class GuiStateTexture extends GuiTexturedElement {

    private static final Identifier stateHolder = MekanismGenerators.rl("state/holder");

    private final BooleanSupplier onSupplier;
    private final Identifier onTexture;
    private final Identifier offTexture;

    public GuiStateTexture(IGuiWrapper gui, int x, int y, BooleanSupplier onSupplier, Identifier onTexture, Identifier offTexture) {
        super(stateHolder, gui, x, y, 16, 16);
        this.onSupplier = onSupplier;
        this.onTexture = onTexture;
        this.offTexture = offTexture;
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        Identifier resource = onSupplier.getAsBoolean() ? onTexture : offTexture;
        graphics.blitSprite(GuiPipeline.TEXTURED, resource, getX() + 2, getY() + 2, width - 4, height - 4);
    }
}