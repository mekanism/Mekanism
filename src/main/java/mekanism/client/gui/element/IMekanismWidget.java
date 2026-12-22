package mekanism.client.gui.element;

import net.minecraft.client.gui.navigation.ScreenRectangle;

public interface IMekanismWidget {

    ScreenRectangle getTooltipRectangle();

    default void tick() {
    }

    //TODO - 26.4: Re-evaluate this and implement as appropriate
    default boolean noNarrator() {
        return false;
    }

    boolean areCoordinatesInRectangleBasic(double x, double y);
}