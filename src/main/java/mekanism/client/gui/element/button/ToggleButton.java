package mekanism.client.gui.element.button;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class ToggleButton extends MekanismImageButton {

    private static final Identifier TOGGLE = Mekanism.rl("button/toggle");
    private static final Identifier TOGGLE_FLIPPED = Mekanism.rl("button/toggle_flipped");

    private final Identifier flipped;
    private final BooleanSupplier toggled;
    @Nullable
    private final Tooltip yes;
    @Nullable
    private final Tooltip no;

    public ToggleButton(IGuiWrapper gui, int x, int y, BooleanSupplier toggled, Predicate<InputWithModifiers> onPress, ILangEntry langEntry) {
        this(gui, x, y, 18, toggled, onPress, langEntry);
    }

    public ToggleButton(IGuiWrapper gui, int x, int y, int size, BooleanSupplier toggled, Predicate<InputWithModifiers> onPress, ILangEntry langEntry) {
        Component tooltip = langEntry.translate();
        this(gui, x, y, size, size, TOGGLE, TOGGLE_FLIPPED, toggled, onPress, tooltip, tooltip);
    }

    public ToggleButton(IGuiWrapper gui, int x, int y, int width, int height, Identifier toggle, Identifier flipped,
          BooleanSupplier toggled, Predicate<InputWithModifiers> onPress, @Nullable Component yes, @Nullable Component no) {
        super(gui, x, y, width, height, toggle, onPress);
        this.toggled = toggled;
        this.flipped = flipped;
        this.yes = yes == null ? null : Tooltip.create(yes);
        this.no = no == null ? null : Tooltip.create(no);
    }

    @Override
    protected Identifier getResource() {
        return toggled.getAsBoolean() ? flipped : super.getResource();
    }

    @Override
    protected void updateTooltip() {
        setTooltip(toggled.getAsBoolean() ? yes : no);
    }
}