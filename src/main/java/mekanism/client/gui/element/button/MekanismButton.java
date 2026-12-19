package mekanism.client.gui.element.button;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.Nullable;

/// Extends our "Widget" class (GuiElement) instead of Button so that we can easier utilize common code
public class MekanismButton extends GuiElement {

    private final Predicate<InputWithModifiers> onLeftClick;
    @Nullable
    private final Predicate<InputWithModifiers> onRightClick;
    @Nullable
    private BooleanSupplier checkActive;
    @Nullable
    private WidgetSprites buttonBackground = GuiUtils.DEFAULT_BUTTON_BACKGROUND;

    public MekanismButton(IGuiWrapper gui, int x, int y, int width, int height, Component text, Predicate<InputWithModifiers> onLeftClick) {
        this(gui, x, y, width, height, text, onLeftClick, onLeftClick);
        //TODO: Decide if default implementation for right clicking should be do nothing, or act as left click
    }

    public MekanismButton(IGuiWrapper gui, int x, int y, int width, int height, Component text, Predicate<InputWithModifiers> onLeftClick, @Nullable Predicate<InputWithModifiers> onRightClick) {
        super(gui, x, y, width, height, text);
        this.onLeftClick = Objects.requireNonNull(onLeftClick, "Buttons must have a left click behavior");
        this.onRightClick = onRightClick;
    }

    public MekanismButton setCheckActive(BooleanSupplier checkActive) {
        this.checkActive = checkActive;
        this.active = checkActive.getAsBoolean();
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (checkActive != null) {
            active = checkActive.getAsBoolean();
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.isLeftMouse()) {
            onLeftClick.test(event);
        } else if (event.isRightMouse() && onRightClick != null) {
            onRightClick.test(event);
        }
    }

    @Override
    public boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        //Only allow right-clicking if we have a right click behavior/action
        return buttonInfo.isLeftMouse() || buttonInfo.isRightMouse() && onRightClick != null;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        //From AbstractButton with an additional check of validating that it is focused
        if (isActive() && isFocused() && event.isSelection()) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            return onLeftClick.test(event);
        }
        return super.keyPressed(event);
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        extractButtonBackground(graphics);
        Component text = getMessage();
        //Only attempt to draw the message if we have a message to draw
        if (!text.getString().isEmpty()) {
            int color = ARGB.color(alpha, getButtonTextColor());
            //Note: We add one to the button height as it is considered bounds, and we want to include the bottom pixel of the button in our calculations of where the text should land
            drawScrollingString(graphics, text, getX(), getY(), TextAlignment.CENTER, color, getWidth(), getHeight() + 1, 2, displayButtonTextShadow(), getTimeOpened());
        }
    }

    protected void extractButtonBackground(GuiGraphicsExtractor graphics) {
        if (buttonBackground != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, buttonBackground.get(isActive(), isHighlighted()), getX(), getY(), getWidth(), getHeight(), getButtonBlitColor());
        }
    }

    protected int getButtonBlitColor() {
        return CommonColors.WHITE;//no color by default
    }

    public void setButtonBackground(@Nullable WidgetSprites buttonBackground) {
        this.buttonBackground = buttonBackground;
    }

    protected int getButtonTextColor() {
        return getLabelTextColor();
    }

    protected boolean displayButtonTextShadow() {
        return true;
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        playButtonClickSound(soundHandler);
    }

    @Override
    protected boolean isValidLeaf() {
        return true;
    }
}