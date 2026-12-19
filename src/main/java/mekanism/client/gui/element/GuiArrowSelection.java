package mekanism.client.gui.element;

import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class GuiArrowSelection extends MekanismWidget {

    private static final Identifier ARROW = Mekanism.rl("arrow_selection");

    private final Supplier<@Nullable Component> targetText;

    public GuiArrowSelection(IGuiWrapper gui, int x, int y, Supplier<@Nullable Component> targetText) {
        super(gui, x, y, 33, 19);
        this.targetText = targetText;
    }

    @Override
    protected boolean areCoordinatesOverElement(double x, double y) {
        //Tweak default area check for if the position over the element
        return x >= getX() + 16 && y >= getY() + 1 && x < getRight() - 1 && y < getBottom() - 1;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, ARROW, getX(), getY(), getWidth(), getHeight());
        Component component = targetText.get();
        if (component != null) {
            drawScrollingString(graphics, component, getRight(), getY() + 6, TextAlignment.LEFT, screenTextColor(), 15, 1, false);
        }
    }
}