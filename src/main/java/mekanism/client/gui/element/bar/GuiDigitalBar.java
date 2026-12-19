package mekanism.client.gui.element.bar;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public class GuiDigitalBar extends GuiBar<IBarInfoHandler> {

    private static final Identifier DIGITAL_BAR = Mekanism.rl("bar/digital");
    private static final Identifier INTERNAL = Mekanism.rl("bar/digital_internal");

    public GuiDigitalBar(IGuiWrapper gui, IBarInfoHandler handler, int x, int y, int width) {
        super(gui, handler, x, y, width - 2, 6, true);
    }

    @Override
    protected void renderBarContents(GuiGraphicsExtractor graphics, double handlerLevel) {
        graphics.blitSprite(GuiPipeline.TEXTURED, INTERNAL, getX() + 1, getY() + 1, calculateSize(handlerLevel, width - 2), height - 2);
    }

    @Override
    protected Identifier getBarTexture() {
        return DIGITAL_BAR;
    }
}
