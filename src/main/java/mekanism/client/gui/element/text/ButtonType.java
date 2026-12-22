package mekanism.client.gui.element.text;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.common.Mekanism;
import net.minecraft.client.input.InputWithModifiers;

public enum ButtonType {
    NORMAL(builder -> builder.icon(Mekanism.rl("button/checkmark"))),
    DIGITAL(builder -> builder.icon(Mekanism.rl("button/checkmark_digital")).background(GuiUtils.DIGITAL_BUTTON_BACKGROUND));

    private final UnaryOperator<MekanismButton.Builder<?>> buttonCreator;

    ButtonType(UnaryOperator<MekanismButton.Builder<?>> buttonCreator) {
        this.buttonCreator = buttonCreator;
    }

    public MekanismButton getButton(GuiTextField field, Consumer<InputWithModifiers> callback) {
        return buttonCreator.apply(MekanismButton.iconBuilder(field.gui(), callback)
              .squareBounds(field.getRelativeRight() - field.getHeight(), field.getRelativeY(), field.getHeight()))
              .build();
    }
}