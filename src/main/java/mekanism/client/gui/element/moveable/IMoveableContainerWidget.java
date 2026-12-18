package mekanism.client.gui.element.moveable;

import java.util.List;
import mekanism.client.gui.IGuiWrapper;
import org.jetbrains.annotations.MustBeInvokedByOverriders;

public interface IMoveableContainerWidget extends IMoveableWidget {

    List<? extends IMoveableWidget> children();

    @Override
    @MustBeInvokedByOverriders
    default void onWindowClose() {
        IMoveableWidget.super.onWindowClose();
        for (IMoveableWidget child : children()) {
            child.onWindowClose();
        }
    }

    @Override
    default void transferToNewGuiInternal(IGuiWrapper gui) {
        IMoveableWidget.super.transferToNewGuiInternal(gui);
        for (IMoveableWidget child : children()) {
            child.transferToNewGuiInternal(gui);
        }
    }

    @Override
    default void resize(int prevLeft, int prevTop, int left, int top) {
        IMoveableWidget.super.resize(prevLeft, prevTop, left, top);
        for (IMoveableWidget child : children()) {
            child.resize(prevLeft, prevTop, left, top);
        }
    }

    @Override
    default void move(int changeX, int changeY) {
        IMoveableWidget.super.move(changeX, changeY);
        for (IMoveableWidget child : children()) {
            child.move(changeX, changeY);
        }
    }
}