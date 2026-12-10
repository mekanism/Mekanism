package mekanism.client.gui.element;

import mekanism.client.gui.IGuiWrapper;
import net.minecraft.client.gui.layouts.LayoutElement;

public interface IMoveableWidget extends LayoutElement {

    IGuiWrapper gui();

    /// Transfers this [GuiElement] to a new parent [IGuiWrapper], and moves elements as needed.
    default void transferToNewGui(IGuiWrapper gui) {
        int prevLeft = gui.getLeftPos();
        int prevTop = gui.getTopPos();
        //Use a separate method to update the guiObj for the element and all children
        // so that resize only gets called once
        transferToNewGuiInternal(gui);
        resize(prevLeft, prevTop, gui.getLeftPos(), gui.getTopPos());
    }

    /// @apiNote Do not directly call this from other classes
    void transferToNewGuiInternal(IGuiWrapper gui);

    default int getRelativeRight() {
        return getRelativeX() + getWidth();
    }

    default int getRelativeBottom() {
        return getRelativeY() + getHeight();
    }

    int getRelativeX();

    int getRelativeY();

    void updateRelativePositions(int relativeX, int relativeY);

    /// @apiNote prevLeft and prevTop may be equal to left and top when things are being reinitialized such as when returning from viewing recipes in JEI.
    default void resize(int prevLeft, int prevTop, int left, int top) {
        setPosition(getX() - prevLeft + left, getY() - prevTop + top);
    }

    default void move(int changeX, int changeY) {
        setPosition(getX() + changeX, getY() + changeY);
        //Note: When moving we need to adjust our relative position but when resizing, we don't as we are relative to the
        // positions changing when resizing, instead of moving where we are in relation to
        updateRelativePositions(getRelativeX() + changeX, getRelativeY() + changeY);
    }
}