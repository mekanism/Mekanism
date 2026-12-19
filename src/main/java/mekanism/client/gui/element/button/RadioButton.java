package mekanism.client.gui.element.button;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.jspecify.annotations.Nullable;

public class RadioButton extends MekanismButton {

    public static final Identifier BASE = Mekanism.rl("button/radio/base");
    public static final Identifier HOVERED = Mekanism.rl("button/radio/hovered");
    public static final Identifier NO_SELECTED = Mekanism.rl("button/radio/no_selected");
    public static final Identifier SELECTED = Mekanism.rl("button/radio/selected");
    public static final int RADIO_SIZE = 8;

    @Nullable
    private final Tooltip toggledComponent;
    @Nullable
    private final Tooltip altComponent;
    private final BooleanSupplier toggled;

    public RadioButton(IGuiWrapper gui, int x, int y, BooleanSupplier toggled, Predicate<InputWithModifiers> onPress, Component toggledComponent, Component altComponent) {
        super(gui, x, y, RADIO_SIZE, RADIO_SIZE, CommonComponents.EMPTY, onPress);
        this.toggled = toggled;
        this.toggledComponent = Tooltip.create(toggledComponent);
        this.altComponent = Tooltip.create(altComponent);
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        if (toggled.getAsBoolean()) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SELECTED, getX(), getY(), getWidth(), getHeight());
        } else {
            graphics.blitSprite(GuiPipeline.TEXTURED, isHighlighted() ? HOVERED : BASE, getX(), getY(), getWidth(), getHeight());
        }
    }

    @Override
    protected void updateTooltip() {
        setTooltip(toggled.getAsBoolean() ? toggledComponent : altComponent);
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        Holder<SoundEvent> clickSound = this.toggled.getAsBoolean() ? MekanismSounds.BEEP_OFF : MekanismSounds.BEEP_ON;
        soundHandler.play(SimpleSoundInstance.forUI(clickSound, 1, 1));
    }
}