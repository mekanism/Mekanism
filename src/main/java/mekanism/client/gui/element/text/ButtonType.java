package mekanism.client.gui.element.text;

import java.util.function.BiFunction;
import java.util.function.Predicate;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.element.button.MekanismImageButton;
import mekanism.common.Mekanism;
import net.minecraft.client.input.InputWithModifiers;

public enum ButtonType {
    NORMAL((field, callback) -> new MekanismImageButton(field.gui(), field.getRelativeRight() - field.getHeight(), field.getRelativeY(),
          field.getHeight(), Mekanism.rl("button/checkmark"), callback)),
    DIGITAL((field, callback) -> {
        MekanismImageButton ret = new MekanismImageButton(field.gui(), field.getRelativeRight() - field.getHeight(), field.getRelativeY(),
              field.getHeight(), Mekanism.rl("button/checkmark_digital"), callback);
        ret.setButtonBackground(GuiUtils.DIGITAL_BUTTON_BACKGROUND);
        return ret;
    });

    private final BiFunction<GuiTextField, Predicate<InputWithModifiers>, MekanismImageButton> buttonCreator;

    ButtonType(BiFunction<GuiTextField, Predicate<InputWithModifiers>, MekanismImageButton> buttonCreator) {
        this.buttonCreator = buttonCreator;
    }

    public MekanismImageButton getButton(GuiTextField field, Predicate<InputWithModifiers> callback) {
        return buttonCreator.apply(field, callback);
    }
}