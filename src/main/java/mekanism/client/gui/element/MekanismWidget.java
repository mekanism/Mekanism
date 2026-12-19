package mekanism.client.gui.element;

import mekanism.api.text.ILangEntry;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.moveable.IMoveableWidget;
import mekanism.client.gui.element.moveable.MoveableWidgetPositioning;
import mekanism.client.gui.tooltip.TooltipUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;
import org.jspecify.annotations.Nullable;

public abstract class MekanismWidget extends AbstractWidget implements IMoveableWidget {

    private final MoveableWidgetPositioning widgetPositioning;

    public MekanismWidget(IGuiWrapper gui, int x, int y, int width, int height) {
        this(gui, x, y, width, height, CommonComponents.EMPTY);
    }

    public MekanismWidget(IGuiWrapper gui, int x, int y, int width, int height, Component text) {
        this.widgetPositioning = new MoveableWidgetPositioning(gui, x, y);
        super(gui.getLeftPos() + x, gui.getTopPos() + y, width, height, text);
    }

    @Override
    public MoveableWidgetPositioning moveableWidgetPositioning() {
        return widgetPositioning;
    }

    //TODO - 26.4: Try to add support for this
    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        //TODO: See GuiMekanism#addRenderableWidget for more details, and also figure out how to make this properly support nested narratables
        // as some of our GuiElements have sub GuiElements and those are the ones we actually would want to narrate
    }

    /// Override to ensure we also check that no window is blocking it
    @Override
    protected final boolean areCoordinatesInRectangle(double x, double y) {
        return areCoordinatesInRectangleBasic(x, y) && widgetPositioning.hasNoOverlappingWindow();
    }

    protected boolean areCoordinatesInRectangleBasic(double x, double y) {
        return areCoordinatesOverElement(x, y);
    }

    protected boolean areCoordinatesOverElement(double x, double y) {
        return super.areCoordinatesInRectangle(x, y);
    }

    protected ScreenRectangle getTooltipRectangle() {
        return getRectangle();
    }

    public void setTooltip(ILangEntry langEntry) {
        setTooltip(TooltipUtils.create(langEntry));
    }

    protected void clearTooltip() {
        setTooltip((Tooltip) null);
    }

    //TODO - 26.4: Re-evaluate this and if we can update the tooltip in a spot that doesn't then require the mouse positioning
    protected void updateTooltip(int mouseX, int mouseY) {
        updateTooltip();
    }

    protected void updateTooltip() {
    }

    @Override
    protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
        //Based on SlotWidget#extractTooltipForNextRenderPass
        //TODO - 26.4: Do we need the active check here?
        if (isActive() && isHighlighted()) {
            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();
            updateTooltip(mouseX, mouseY);
            //Instead of calling super we use our own tooltip rectangle
            //TODO - 26.4: Should this only be super.isFocused()?
            tooltip.refreshTooltipForNextRenderPass(graphics, graphics.mouseX(), graphics.mouseY(), isHovered(), isFocused(), getTooltipRectangle());
        }
    }

    protected TooltipFlag getTooltipFlag() {
        return ClientTooltipFlag.of(Minecraft.getInstance().options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
    }

    @Override
    public int getLabelTextColor() {
        if (labelTextColor != null) {
            return labelTextColor;
        }
        return isActive() ? activeButtonTextColor() : inactiveButtonTextColor();
    }

    @Nullable
    @Override
    public ComponentPath getCurrentFocusPath() {
        return isFocused() && isValidLeaf() ? ComponentPath.leaf(this) : null;
    }

    @Nullable
    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        if (!isActive()) {
            return null;
        }
        //Logic from super but modified to support checking if it is a valid leaf
        return isFocused() || !isValidLeaf() ? null : ComponentPath.leaf(this);
    }

    //TODO - 26.4: Evaluate what other implementations should allow this
    protected boolean isValidLeaf() {
        return false;
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
    }

    public void tick() {
    }

    @Override
    public void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        super.onDrag(event, deltaX, deltaY);
    }
}