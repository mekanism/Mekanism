package mekanism.client.gui.element;

import java.util.function.BooleanSupplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public class GuiBigLight extends MekanismWidget {

    private static final Identifier ENABLED = Mekanism.rl("light/big/enabled");
    private static final Identifier DISABLED = Mekanism.rl("light/big/disabled");
    private final BooleanSupplier lightSupplier;

    public GuiBigLight(IGuiWrapper gui, int x, int y, BooleanSupplier lightSupplier) {
        super(gui, x, y, 14, 14);
        this.lightSupplier = lightSupplier;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiInnerScreen.SCREEN, getX(), getY(), getWidth(), getHeight());
        graphics.blitSprite(GuiPipeline.TEXTURED, lightSupplier.getAsBoolean() ? ENABLED : DISABLED, getX() + 1, getY() + 1, width - 2, height - 2);
    }
}