package mekanism.client.gui.element.button;

import java.util.function.BooleanSupplier;
import mekanism.client.gui.IGuiWrapper;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class TooltipToggleButton extends MekanismImageButton {

    private final BooleanSupplier isToggled;
    @Nullable
    private final Tooltip yes;
    @Nullable
    private final Tooltip no;

    public TooltipToggleButton(IGuiWrapper gui, int x, int y, int size, Identifier resource, BooleanSupplier isToggled, IClickable<MekanismButton> onPress, Component yes, Component no) {
        super(gui, x, y, size, resource, onPress);
        this.isToggled = isToggled;
        this.yes = Tooltip.create(yes);
        this.no = Tooltip.create(no);
    }

    public TooltipToggleButton(IGuiWrapper gui, int x, int y, int size, Identifier resource, BooleanSupplier isToggled, IClickable<MekanismButton> onLeftClick, IClickable<MekanismButton> onRightClick,
          @Nullable Tooltip yes, @Nullable Tooltip no) {
        super(gui, x, y, size, size, resource, onLeftClick, onRightClick);
        this.isToggled = isToggled;
        this.yes = yes;
        this.no = no;
    }

    @Override
    protected void updateTooltip() {
        setTooltip(isToggled.getAsBoolean() ? yes : no);
    }
}