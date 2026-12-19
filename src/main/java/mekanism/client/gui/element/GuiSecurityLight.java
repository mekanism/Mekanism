package mekanism.client.gui.element;

import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public class GuiSecurityLight extends MekanismWidget {

    private final Supplier<SecurityLight> lightSupplier;

    public GuiSecurityLight(IGuiWrapper gui, int x, int y, Supplier<SecurityLight> lightSupplier) {
        super(gui, x, y, 8, 8);
        this.lightSupplier = lightSupplier;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiInnerScreen.SCREEN, getX(), getY(), getWidth(), getHeight());
        graphics.blitSprite(GuiPipeline.TEXTURED, lightSupplier.get().texture(), getX() + 1, getY() + 1, width - 2, height - 2);
    }

    public enum SecurityLight {
        ENABLED("enabled"),
        DISABLED("disabled"),
        NOT_APPLICABLE("not_applicable");

        private final Identifier texture;

        SecurityLight(String texture) {
            this.texture = Mekanism.rl("light/security/" + texture);
        }

        public Identifier texture() {
            return texture;
        }
    }
}