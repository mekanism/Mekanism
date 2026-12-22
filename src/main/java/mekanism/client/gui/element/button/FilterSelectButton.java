package mekanism.client.gui.element.button;

import java.util.function.Consumer;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.InputWithModifiers;
import org.jspecify.annotations.Nullable;

public class FilterSelectButton extends MekanismButton {

    private static final WidgetSprites UP_ARROW = new WidgetSprites(Mekanism.rl("button/filter_arrow/up"), Mekanism.rl("button/filter_arrow/up_hovered"));
    private static final WidgetSprites DOWN_ARROW = new WidgetSprites(Mekanism.rl("button/filter_arrow/down"), Mekanism.rl("button/filter_arrow/down_hovered"));
    @Nullable
    private static final Tooltip MOVE_UP = TooltipUtils.create(MekanismLang.MOVE_UP, MekanismLang.MOVE_TO_TOP);
    @Nullable
    private static final Tooltip MOVE_DOWN = TooltipUtils.create(MekanismLang.MOVE_DOWN, MekanismLang.MOVE_TO_BOTTOM);

    private final boolean down;

    public FilterSelectButton(IGuiWrapper gui, int x, int y, boolean down, Consumer<InputWithModifiers> onPress) {
        this.down = down;
        super(iconBuilder(gui, onPress)
              .bounds(x, y, 11, 7)
              .background(down ? DOWN_ARROW : UP_ARROW)
              .tooltip(down ? MOVE_DOWN : MOVE_UP));
    }

    /// Tweak default area check for if the position over the element
    @Override
    public boolean areCoordinatesInRectangleBasic(double x, double y) {
        if (super.areCoordinatesInRectangleBasic(x, y)) {
            //First we do a basic check to see if we are over the button if it was a rectangle rather than a triangle.
            double xShifted = x - getX();
            double yShifted = y - getY();
            //Next we check it against the shapes of the different buttons
            if (this.down) {
                if (yShifted < 2) {
                    return true;
                } else if (yShifted < 3) {
                    return xShifted >= 1 && xShifted < 10;
                } else if (yShifted < 4) {
                    return xShifted >= 2 && xShifted < 9;
                } else if (yShifted < 5) {
                    return xShifted >= 3 && xShifted < 8;
                } else if (yShifted < 6) {
                    return xShifted >= 4 && xShifted < 7;
                }
                //else yShifted < 7
                return xShifted >= 5 && xShifted < 6;
            }
            //Up arrow
            if (yShifted < 1) {
                return xShifted >= 5 && xShifted < 6;
            } else if (yShifted < 2) {
                return xShifted >= 4 && xShifted < 7;
            } else if (yShifted < 3) {
                return xShifted >= 3 && xShifted < 8;
            } else if (yShifted < 4) {
                return xShifted >= 2 && xShifted < 9;
            } else if (yShifted < 5) {
                return xShifted >= 1 && xShifted < 10;
            }
            //else yShifted < 7
            return true;
        }
        return false;
    }
}