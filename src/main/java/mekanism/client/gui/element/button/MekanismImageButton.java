package mekanism.client.gui.element.button;

import java.util.function.Predicate;
import mekanism.client.gui.IGuiWrapper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;

public class MekanismImageButton extends MekanismButton {

    private final Identifier resourceLocation;

    public MekanismImageButton(IGuiWrapper gui, int x, int y, int size, Identifier resource, Predicate<InputWithModifiers> onPress) {
        this(gui, x, y, size, size, resource, onPress);
    }

    public MekanismImageButton(IGuiWrapper gui, int x, int y, int width, int height, Identifier resource, Predicate<InputWithModifiers> onPress) {
        this(gui, x, y, width, height, resource, onPress, onPress);
        //TODO: Decide if default implementation for right clicking should be do nothing, or act as left click
    }

    public MekanismImageButton(IGuiWrapper gui, int x, int y, int width, int height, Identifier resource, Predicate<InputWithModifiers> onLeftClick, Predicate<InputWithModifiers> onRightClick) {
        super(gui, x, y, width, height, CommonComponents.EMPTY, onLeftClick, onRightClick);
        this.resourceLocation = resource;
    }

    @Override
    public void extractButtonBackground(GuiGraphicsExtractor graphics) {
        super.extractButtonBackground(graphics);
        graphics.blitSprite(GuiPipeline.TEXTURED, getResource(), getX(), getY(), getWidth(), getHeight());
    }

    protected Identifier getResource() {
        return resourceLocation;
    }
}