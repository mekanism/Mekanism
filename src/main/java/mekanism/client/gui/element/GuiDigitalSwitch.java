package mekanism.client.gui.element;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.jspecify.annotations.Nullable;

public class GuiDigitalSwitch extends MekanismWidget {

    public static final Identifier SELECTED = Mekanism.rl("switch/selected");
    public static final Identifier UNSELECTED = Mekanism.rl("switch/unselected");
    public static final int BUTTON_SIZE_X = 15, BUTTON_SIZE_Y = 8;

    private final SwitchType type;
    @Nullable
    private final Identifier icon;
    private final BooleanSupplier stateSupplier;
    private final Predicate<InputWithModifiers> onToggle;

    public GuiDigitalSwitch(IGuiWrapper gui, int x, int y, @Nullable Identifier icon, BooleanSupplier stateSupplier, Predicate<InputWithModifiers> onToggle, SwitchType type) {
        super(gui, x, y, type.width, type.height);
        this.type = type;
        this.icon = icon;
        this.stateSupplier = stateSupplier;
        this.onToggle = onToggle;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int switchX = getX() + type.switchX;
        int switchY = getY() + type.switchY;
        boolean state = stateSupplier.getAsBoolean();
        graphics.blitSprite(GuiPipeline.TEXTURED, state ? SELECTED : UNSELECTED, switchX, switchY, BUTTON_SIZE_X, BUTTON_SIZE_Y);
        drawScaledScrollingString(graphics, MekanismLang.ON.translate(), switchX, switchY, TextAlignment.CENTER, 0xFF101010, BUTTON_SIZE_X, 1, false, 0.6F);
        graphics.blitSprite(GuiPipeline.TEXTURED, state ? UNSELECTED : SELECTED, switchX, switchY + BUTTON_SIZE_Y + 1, BUTTON_SIZE_X, BUTTON_SIZE_Y);
        drawScaledScrollingString(graphics, MekanismLang.OFF.translate(), switchX, switchY + BUTTON_SIZE_Y + 1, TextAlignment.CENTER, 0xFF101010, BUTTON_SIZE_X, 1, false, 0.6F);
        if (icon != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, icon, getX() + type.iconX, getY() + type.iconY, 5, 5);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        onToggle.test(event);
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        Holder<SoundEvent> clickSound = this.stateSupplier.getAsBoolean() ? MekanismSounds.BEEP_OFF : MekanismSounds.BEEP_ON;
        soundHandler.play(SimpleSoundInstance.forUI(clickSound, 1, 1));
    }

    @Override
    protected boolean isValidLeaf() {
        return true;
    }

    public enum SwitchType {
        LOWER_ICON(BUTTON_SIZE_X, BUTTON_SIZE_Y * 2 + 15, 0, 0, 5, 21),
        LEFT_ICON(BUTTON_SIZE_X + 15, BUTTON_SIZE_Y * 2, 15, 0, 5, 6);

        private final int iconX, iconY;
        private final int width, height;
        private final int switchX, switchY;

        SwitchType(int width, int height, int switchX, int switchY, int iconX, int iconY) {
            this.width = width;
            this.height = height;
            this.iconX = iconX;
            this.iconY = iconY;
            this.switchX = switchX;
            this.switchY = switchY;
        }
    }
}
