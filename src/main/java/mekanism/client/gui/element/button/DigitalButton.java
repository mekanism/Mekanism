package mekanism.client.gui.element.button;

import mekanism.api.text.ILangEntry;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.lib.Color;

public class DigitalButton extends TranslationButton {

    public DigitalButton(IGuiWrapper gui, int x, int y, int width, int height, ILangEntry translationHelper, IClickable<MekanismButton> onPress) {
        super(gui, x, y, width, height, translationHelper, onPress, null);
        setButtonBackground(DIGITAL_BUTTON_BACKGROUND);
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