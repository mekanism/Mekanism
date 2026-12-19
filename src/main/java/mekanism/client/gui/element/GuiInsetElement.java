package mekanism.client.gui.element;

import java.util.function.BooleanSupplier;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.render.MekanismGuiPipelines;
import mekanism.common.inventory.warning.ISupportsWarning;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public abstract class GuiInsetElement<DATA_SOURCE extends @Nullable Object> extends GuiSideHolder implements ISupportsWarning<GuiInsetElement<DATA_SOURCE>> {

    protected final int border;
    protected final int innerWidth;
    protected final int innerHeight;
    protected final DATA_SOURCE dataSource;
    protected final Identifier overlay;

    @Nullable
    protected BooleanSupplier warningSupplier;
    @Nullable
    private WidgetSprites buttonBackground = GuiUtils.DEFAULT_BUTTON_BACKGROUND;

    public GuiInsetElement(Identifier overlay, IGuiWrapper gui, DATA_SOURCE dataSource, int x, int y, int height, int innerSize, boolean left) {
        super(gui, x, y, height, left);
        this.overlay = overlay;
        this.dataSource = dataSource;
        this.innerWidth = innerSize;
        this.innerHeight = innerSize;
        //TODO: decide what to do if this doesn't divide nicely
        this.border = (this.width - this.innerWidth) / 2;
        this.active = true;
    }

    @Override
    public GuiInsetElement<DATA_SOURCE> warning(WarningType type, BooleanSupplier warningSupplier) {
        this.warningSupplier = ISupportsWarning.compound(this.warningSupplier, gui().trackWarning(type, warningSupplier));
        return this;
    }

    public void setButtonBackground(@Nullable WidgetSprites buttonBackground) {
        this.buttonBackground = buttonBackground;
    }

    @Override
    protected boolean areCoordinatesOverElement(double x, double y) {
        //TODO - 26.4: Re-evaluate if the tab overlay is properly recognized with the changes we did to how it does the basic check
        int buttonX = getX() + getLeftInset();
        int buttonY = getY() + getVerticalInset();
        //Tweak default area check for if the position over the element
        return x >= buttonX && y >= buttonY && x < buttonX + innerWidth && y < buttonY + innerHeight;
    }

    private int getLeftInset() {
        return border + (left ? 1 : -1);
    }

    private int getVerticalInset() {
        return border;
    }

    protected Identifier getOverlay() {
        return overlay;
    }

    @Override
    protected void extractHolderRenderState(GuiGraphicsExtractor graphics) {
        boolean warning = warningSupplier != null && warningSupplier.getAsBoolean();
        if (warning) {
            graphics.blitSprite(GuiPipeline.TEXTURED, getResource(), getX(), getY(), width, height);
            //Draw the warning overlay (multiply-blended)
            graphics.blitSprite(MekanismGuiPipelines.GUI_TEXTURED_DST_COLOR, GuiUtils.WARNING_TEXTURE, getX(), getY(), width, height);
        } else {
            super.extractHolderRenderState(graphics);
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        super.extractWidgetRenderState(graphics);
        int buttonX = getX() + getLeftInset();
        int buttonY = getY() + getVerticalInset();
        //Draw the button background
        if (buttonBackground != null) {
            //Validate the background didn't get set to none by a child
            graphics.blitSprite(GuiPipeline.TEXTURED, buttonBackground.get(isActive(), isHighlighted()), buttonX, buttonY, innerWidth, innerHeight);
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, getOverlay(), buttonX, buttonY, innerWidth, innerHeight);
    }

    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(getX() + getLeftInset(), getY() + getVerticalInset(), innerWidth, innerHeight);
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