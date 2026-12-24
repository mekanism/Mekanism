package mekanism.client.gui.element.moveable;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.GuiWindow;
import net.minecraft.client.gui.layouts.LayoutElement;
import org.jspecify.annotations.Nullable;

public final class MoveableWidgetPositioning {

    private final IGuiWrapper gui;
    private int relativeX;
    private int relativeY;
    @Nullable
    private GuiWindow parentWindow;

    public MoveableWidgetPositioning(IGuiWrapper gui, LayoutElement layoutElement) {
        this(gui, layoutElement.getX() - gui.getLeftPos(), layoutElement.getY() - gui.getTopPos());
    }

    public MoveableWidgetPositioning(IGuiWrapper gui, int relativeX, int relativeY) {
        this.gui = gui;
        this.relativeX = relativeX;
        this.relativeY = relativeY;
    }

    public void updateRelativePositions(int relativeX, int relativeY) {
        this.relativeX = relativeX;
        this.relativeY = relativeY;
    }

    public IGuiWrapper gui() {
        return gui;
    }

    public int relativeX() {
        return relativeX;
    }

    public int relativeY() {
        return relativeY;
    }

    public void setParentWindow(@Nullable GuiWindow parentWindow) {
        this.parentWindow = parentWindow;
    }

    public void inheritParentWindow(MoveableWidgetPositioning parent) {
        this.parentWindow = parent.parentWindow;
    }

    public boolean hasNoOverlappingWindow() {
        //If the mouse is over this element, check if there is a window that would intercept the mouse
        GuiWindow window = gui.getWindowHovering(parentWindow);
        //If there is and this element is not part of that window, then mark that our mouse is not over the element
        return window == null || window == parentWindow;
    }
}