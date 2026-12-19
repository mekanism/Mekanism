package mekanism.client.gui.element.button;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import mekanism.client.gui.IGuiWrapper;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class TooltipToggleButton extends MekanismImageButton {

    private final BooleanSupplier isToggled;
    @Nullable
    private final Tooltip yes;
    @Nullable
    private final Tooltip no;

    public TooltipToggleButton(IGuiWrapper gui, int x, int y, int size, Identifier resource, BooleanSupplier isToggled, Predicate<InputWithModifiers> onPress, Component yes, Component no) {
        super(gui, x, y, size, resource, onPress);
        this.isToggled = isToggled;
        this.yes = Tooltip.create(yes);
        this.no = Tooltip.create(no);
    }

    public TooltipToggleButton(IGuiWrapper gui, int x, int y, int size, Identifier resource, BooleanSupplier isToggled, Predicate<InputWithModifiers> onLeftClick,
          Predicate<InputWithModifiers> onRightClick, @Nullable Tooltip yes, @Nullable Tooltip no) {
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