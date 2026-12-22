package mekanism.client.gui.element.moveable;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.IMekanismWidget;
import mekanism.client.render.IFancyFontRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.MustBeInvokedByOverriders;

public interface IMoveableWidget extends LayoutElement, IFancyFontRenderer, IMekanismWidget {

    default void onWindowClose() {
    }

    /// @apiNote prevLeft and prevTop may be equal to left and top when things are being reinitialized such as when returning from viewing recipes in JEI.
    @MustBeInvokedByOverriders
    default void resize(int prevLeft, int prevTop, int left, int top) {
        setPosition(getX() - prevLeft + left, getY() - prevTop + top);
    }

    @MustBeInvokedByOverriders
    default void move(int changeX, int changeY) {
        setPosition(getX() + changeX, getY() + changeY);
        //Note: When moving we need to adjust our relative position but when resizing, we don't as we are relative to the
        // positions changing when resizing, instead of moving where we are in relation to
        MoveableWidgetPositioning widgetPositioning = moveableWidgetPositioning();
        widgetPositioning.updateRelativePositions(widgetPositioning.relativeX() + changeX, widgetPositioning.relativeY() + changeY);
    }

    @Override
    default long getTimeOpened() {
        return gui().getTimeOpened();
    }

    MoveableWidgetPositioning moveableWidgetPositioning();

    @Override
    default ScreenRectangle getTooltipRectangle() {
        return getRectangle();
    }

    @NonExtendable
    default IGuiWrapper gui() {
        return moveableWidgetPositioning().gui();
    }

    @NonExtendable
    default int getGuiLeft() {
        return gui().getLeftPos();
    }

    @NonExtendable
    default int getGuiTop() {
        return gui().getTopPos();
    }

    @NonExtendable
    default int getGuiWidth() {
        return gui().getImageWidth();
    }

    @NonExtendable
    default int getGuiHeight() {
        return gui().getImageHeight();
    }

    @NonExtendable
    default int getGuiRight() {
        return getGuiLeft() + getGuiWidth();
    }

    @NonExtendable
    default int getGuiBottom() {
        return getGuiTop() + getGuiHeight();
    }

    @NonExtendable
    default int getRelativeRight() {
        return getRelativeX() + getWidth();
    }

    @NonExtendable
    default int getRelativeBottom() {
        return getRelativeY() + getHeight();
    }

    @NonExtendable
    default int getRelativeX() {
        return moveableWidgetPositioning().relativeX();
    }

    @NonExtendable
    default int getRelativeY() {
        return moveableWidgetPositioning().relativeY();
    }

    @Override
    @NonExtendable
    default Font font() {
        return gui().font();
    }

    @Override
    @NonExtendable
    default int getImageWidth() {
        return getWidth();
    }
}