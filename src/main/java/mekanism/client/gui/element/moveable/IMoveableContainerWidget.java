package mekanism.client.gui.element.moveable;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import org.jetbrains.annotations.MustBeInvokedByOverriders;

public interface IMoveableContainerWidget extends IMoveableWidget {

    List<AbstractWidget> children();

    @Override
    @MustBeInvokedByOverriders
    default void onWindowClose() {
        IMoveableWidget.super.onWindowClose();
        for (AbstractWidget child : children()) {
            ((IMoveableWidget) child).onWindowClose();
        }
    }

    @Override
    default void resize(int prevLeft, int prevTop, int left, int top) {
        IMoveableWidget.super.resize(prevLeft, prevTop, left, top);
        for (AbstractWidget child : children()) {
            ((IMoveableWidget) child).resize(prevLeft, prevTop, left, top);
        }
    }

    @Override
    default void move(int changeX, int changeY) {
        IMoveableWidget.super.move(changeX, changeY);
        for (AbstractWidget child : children()) {
            ((IMoveableWidget) child).move(changeX, changeY);
        }
    }
}