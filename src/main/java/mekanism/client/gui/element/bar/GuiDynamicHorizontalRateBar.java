package mekanism.client.gui.element.bar;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.render.MekanismGuiPipelines;
import mekanism.common.Mekanism;
import mekanism.common.lib.Color;
import mekanism.common.lib.Color.ColorFunction;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public class GuiDynamicHorizontalRateBar extends GuiBar<IBarInfoHandler> {

    private static final Identifier RATE_BAR = Mekanism.rl("bar/dynamic_rate");

    private final ColorFunction colorFunction;

    public GuiDynamicHorizontalRateBar(IGuiWrapper gui, IBarInfoHandler handler, int x, int y, int width) {
        this(gui, handler, x, y, width, ColorFunction.HEAT);
    }

    public GuiDynamicHorizontalRateBar(IGuiWrapper gui, IBarInfoHandler handler, int x, int y, int width, Color from, Color to) {
        this(gui, handler, x, y, width, ColorFunction.scale(from, to));
    }

    public GuiDynamicHorizontalRateBar(IGuiWrapper gui, IBarInfoHandler handler, int x, int y, int width, ColorFunction colorFunction) {
        super(gui, handler, x, y, width, 8, true);
        this.colorFunction = colorFunction;
    }

    @Override
    protected void renderBarContents(GuiGraphicsExtractor graphics, double handlerLevel) {
        int x0 = getX() + 1;
        int y0 = getY() + 1;
        int barWidth = width - 2;
        int barHeight = height - 2;
        int targetWidth = calculateSize(handlerLevel, barWidth);
        graphics.blitSprite(GuiPipeline.TEXTURED, RATE_BAR, x0 + 1, y0, targetWidth, barHeight);
        for (int i = 0; i < targetWidth; i++) {
            graphics.fill(MekanismGuiPipelines.GUI_DST_COLOR, x0 + i, y0, x0 + i + 1, y0 + barHeight, colorFunction.getColor(i / (float) barWidth).argb());
        }
    }
}