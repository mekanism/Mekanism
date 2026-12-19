package mekanism.client.gui.element.button;

import java.util.function.Predicate;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.lib.Color;
import net.minecraft.client.input.InputWithModifiers;

public class DigitalButton extends TranslationButton {

    public DigitalButton(IGuiWrapper gui, int x, int y, int width, int height, ILangEntry translationHelper, Predicate<InputWithModifiers> onPress) {
        super(gui, x, y, width, height, translationHelper, onPress, null);
        setButtonBackground(GuiUtils.DIGITAL_BUTTON_BACKGROUND);
    }

    @Override
    protected int getButtonTextColor() {
        if (isActive()) {
            if (isHighlighted()) {
                return screenTextColor();
            }
            return Color.argb(screenTextColor()).darken(0.2).argb();
        }
        return Color.argb(screenTextColor()).darken(0.4).argb();
    }

    @Override
    protected boolean displayButtonTextShadow() {
        return false;
    }
}