package mekanism.client.gui.element.button;

import java.util.function.Consumer;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.lib.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public class DigitalButton extends MekanismButton {

    public DigitalButton(IGuiWrapper gui, int x, int y, int width, int height, ILangEntry translationHelper, Consumer<InputWithModifiers> onPress) {
        super(builder(gui, translationHelper, onPress)
              .bounds(x, y, width, height)
              .background(GuiUtils.DIGITAL_BUTTON_BACKGROUND));
    }

    @Override
    protected void extractText(GuiGraphicsExtractor graphics, Component text) {
        int textColor;
        if (isActive()) {
            if (isHighlighted()) {
                textColor = screenTextColor();
            } else {
                textColor = Color.argb(screenTextColor()).darken(0.2).argb();
            }
        } else {
            textColor = Color.argb(screenTextColor()).darken(0.4).argb();
        }
        //Note: We add one to the button height as it is considered bounds, and we want to include the bottom pixel of the button in our calculations of where the text should land
        drawScrollingString(graphics, text, getX(), getY(), TextAlignment.CENTER, ARGB.color(alpha, textColor), getWidth(), getHeight() + 1, 2, false, getTimeOpened());
    }
}