package mekanism.client.gui.element;

import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.render.lib.ColorAtlas.ColorRegistryObject;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public abstract class GuiSideHolder extends GuiElement {

    public static GuiSideHolder armorHolder(IGuiWrapper gui) {
        return create(gui, -26, 62, 98, true, SpecialColors.TAB_ARMOR_SLOTS);
    }

    public static GuiSideHolder create(IGuiWrapper gui, int x, int y, int height, boolean left, ColorRegistryObject tabColor) {
        return new GuiSideHolder(gui, x, y, height, left) {
            @Override
            protected int getTabColor() {
                return tabColor.argb();
            }
        };
    }

    private static final Identifier HOLDER_LEFT = Mekanism.rl("holder_left");
    private static final Identifier HOLDER_RIGHT = Mekanism.rl("holder_right");

    protected final boolean left;

    protected GuiSideHolder(IGuiWrapper gui, int x, int y, int height, boolean left) {
        super(gui, x, y, 26, height);
        this.left = left;
        this.active = false;
    }

    protected abstract int getTabColor();

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        extractHolderRenderState(graphics);
    }

    protected final Identifier getResource() {
        return left ? HOLDER_LEFT : HOLDER_RIGHT;
    }

    protected void extractHolderRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, getResource(), getX(), getY(), width, height, getTabColor());
    }
}