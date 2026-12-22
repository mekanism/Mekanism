package mekanism.client.gui.element.button;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class RadioButton extends MekanismButton {

    public static final Identifier BASE = Mekanism.rl("button/radio/base");
    public static final Identifier HOVERED = Mekanism.rl("button/radio/hovered");
    public static final Identifier NO_SELECTED = Mekanism.rl("button/radio/no_selected");
    public static final Identifier SELECTED = Mekanism.rl("button/radio/selected");
    public static final int RADIO_SIZE = 8;

    private final BooleanSupplier toggled;

    public RadioButton(IGuiWrapper gui, int x, int y, BooleanSupplier toggled, Consumer<InputWithModifiers> onPress, Component toggledComponent, Component altComponent) {
        this.toggled = toggled;
        super(iconBuilder(gui, onPress)
              .squareBounds(x, y, RADIO_SIZE)
              .toggleTooltip(toggled, toggledComponent, altComponent));
    }

    @Override
    protected void extractDefaultSprite(GuiGraphicsExtractor graphics) {
        if (toggled.getAsBoolean()) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SELECTED, getX(), getY(), getWidth(), getHeight());
        } else {
            graphics.blitSprite(GuiPipeline.TEXTURED, isHighlighted() ? HOVERED : BASE, getX(), getY(), getWidth(), getHeight());
        }
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        Holder<SoundEvent> clickSound = this.toggled.getAsBoolean() ? MekanismSounds.BEEP_OFF : MekanismSounds.BEEP_ON;
        soundHandler.play(SimpleSoundInstance.forUI(clickSound, 1, 1));
    }
}