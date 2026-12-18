package mekanism.client.gui.element;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.MultiLayerRenderable;
import mekanism.client.gui.element.moveable.IMoveableContainerWidget;
import mekanism.client.gui.element.moveable.MoveableWidgetPositioning;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;
import org.jspecify.annotations.Nullable;

//Note: We don't just extend AbstractContainerWidget as we want to be able to reference default implementations of AbstractWidget
//TODO - 26.4: Do we want to extend AbstractContainerWidget instead? I don't think we necessarily have any things unless they are scrolling related that the above comment pertains to
// or is it the default implementations for mouse click/release etc that AbstractContainerWidget redirects?
public abstract class GuiElement extends AbstractWidget implements ContainerEventHandler, IMoveableContainerWidget, MultiLayerRenderable, PersistentWidget {

    public static final Identifier WARNING_BACKGROUND_TEXTURE = Mekanism.rl("warning_background");
    public static final Identifier WARNING_TEXTURE = Mekanism.rl("warning");
    public static final WidgetSprites DEFAULT_BUTTON_BACKGROUND = createButtonBackground(Mekanism.rl("button"));
    public static final WidgetSprites DIGITAL_BUTTON_BACKGROUND = createButtonBackground(Mekanism.rl("button_digital"));

    private static WidgetSprites createButtonBackground(Identifier base) {
        return new WidgetSprites(base, base.withSuffix("_inactive"), base.withSuffix("_focus"));
    }

    private final MoveableWidgetPositioning widgetPositioning;
    private final List<GuiElement> children = new ArrayList<>();

    @Nullable
    private GuiEventListener focused;
    private boolean isDragging;

    public GuiElement(IGuiWrapper gui, int x, int y, int width, int height) {
        this(gui, x, y, width, height, CommonComponents.EMPTY);
    }

    public GuiElement(IGuiWrapper gui, int x, int y, int width, int height, Component text) {
        this.widgetPositioning = new MoveableWidgetPositioning(gui, x, y);
        super(gui.getLeftPos() + x, gui.getTopPos() + y, width, height, text);
    }

    //TODO - 26.4: Try to add support for this
    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        //TODO: See GuiMekanism#addRenderableWidget for more details, and also figure out how to make this properly support nested narratables
        // as some of our GuiElements have sub GuiElements and those are the ones we actually would want to narrate
    }

    public void setTooltip(ILangEntry langEntry) {
        setTooltip(TooltipUtils.create(langEntry));
    }

    protected void clearTooltip() {
        setTooltip((Tooltip) null);
    }

    protected <ELEMENT extends GuiElement> ELEMENT addChild(ELEMENT element) {
        children.add(element);
        element.moveableWidgetPositioning().inheritParentWindow(widgetPositioning);
        return element;
    }

    @Override
    public MoveableWidgetPositioning moveableWidgetPositioning() {
        return widgetPositioning;
    }

    @Override
    public final List<GuiElement> children() {
        return children;
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> consumer) {
        super.visitWidgets(consumer);
        for (LayoutElement child : children()) {
            child.visitWidgets(consumer);
        }
    }

    private static boolean childrenContainsElement(ContainerEventHandler eventHandler, GuiEventListener toFind) {
        List<? extends GuiEventListener> children = eventHandler.children();
        if (children.contains(toFind)) {
            return true;
        }
        for (GuiEventListener child : children) {
            if (child instanceof ContainerEventHandler subHandler && childrenContainsElement(subHandler, toFind)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasPersistentData() {
        return children().stream().anyMatch(PersistentWidget::hasPersistentData);
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        int numChildren = children().size();
        GuiElement element = (GuiElement) oldWidget;
        if (numChildren > 0) {
            for (int i = 0; i < element.children().size(); i++) {
                PersistentWidget prevChild = element.children().get(i);
                if (prevChild.hasPersistentData() && i < numChildren) {
                    PersistentWidget child = children().get(i);
                    // we're forced to assume that the children list is the same before and after the resize.
                    // for verification, we run a lightweight class equality check
                    if (child.getClass() == prevChild.getClass()) {
                        child.syncFrom(prevChild);
                    }
                }
            }
        }
    }

    public void openPinnedWindows() {
        for (GuiElement child : children()) {
            child.openPinnedWindows();
        }
    }

    public void tick() {
        for (GuiElement child : children()) {
            child.tick();
        }
    }

    protected ScreenRectangle getTooltipRectangle() {
        return getRectangle();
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

    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        return Optional.ofNullable(GuiUtils.findChild(children(), mouseX, mouseY, AbstractWidget::isMouseOver));
    }

    @Override
    public final boolean isDragging() {
        return this.isDragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.isDragging = dragging;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.focused;
    }

    @Override
    public boolean isFocused() {
        //TODO - 26.4: Re-evaluate this
        return super.isFocused() || getFocused() != null;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener focused) {
        if (this.focused != focused) {
            if (this.focused != null) {
                this.focused.setFocused(false);
            }
            if (focused != null) {
                focused.setFocused(true);
            }
            this.focused = focused;
        }
    }

    @Nullable
    @Override
    public ComponentPath getCurrentFocusPath() {
        GuiEventListener currentFocus = getFocused();
        if (currentFocus != null) {
            return ComponentPath.path(this, currentFocus.getCurrentFocusPath());
        } else if (isFocused()) {
            return ComponentPath.leaf(this);
        }
        return null;
    }

    @Nullable
    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        if (!this.isActive()) {
            return null;
        } else if (isValidLeaf()) {
            return isFocused() ? null : ComponentPath.leaf(this);
        }
        return ContainerEventHandler.super.nextFocusPath(event);
    }

    //TODO - 26.4: Evaluate what other implementations should allow this
    protected boolean isValidLeaf() {
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return GuiUtils.checkChildren(children(), event, GuiEventListener::keyPressed) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return GuiUtils.checkChildrenChar(children(), event, GuiEventListener::charTyped) || super.charTyped(event);
    }

    //TODO - 26.4: Do we need to override mouseScrolled?
    @Override
    protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        //TODO - 1.20.4: For this and onRelease etc do we want to somewhat do something like ContainerEventHandler does
        // where it only does the focused element?
        for (GuiElement element : children()) {
            element.onDrag(event, deltaX, deltaY);
        }
        super.onDrag(event, deltaX, deltaY);
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        setDragging(false);
        for (AbstractWidget element : children()) {
            element.onRelease(event);
        }
        super.onRelease(event);
    }

    /// Override to ensure we also check that no window is blocking it
    @Override
    protected final boolean areCoordinatesInRectangle(double x, double y) {
        boolean inRectangle = areCoordinatesOverElement(x, y);
        if (!inRectangle) {
            inRectangle = GuiUtils.checkChildren(children(), x, y, GuiElement::areChildCoordinatesInRectangle);
        }
        return inRectangle && widgetPositioning.hasNoOverlappingWindow();
    }

    protected boolean areChildCoordinatesInRectangle(double x, double y) {
        //When checking children just do the broader area check to simplify the logic
        // We also can skip checking windows and just let the parent element check if they are covered by the window or not properly
        boolean inRectangle = super.areCoordinatesInRectangle(x, y);
        return inRectangle || GuiUtils.checkChildren(children(), x, y, GuiElement::areChildCoordinatesInRectangle);
    }

    protected boolean areCoordinatesOverElement(double x, double y) {
        return super.areCoordinatesInRectangle(x, y);
    }

    @Override
    public final void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //Note: Vanilla ensures visibility is checked before calling this method
        extractElementRenderState(graphics);
        //Render children just above the background
        extractChildrenRenderState(graphics);
    }

    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
    }

    protected void extractChildrenRenderState(GuiGraphicsExtractor graphics) {
        for (Renderable child : children()) {
            child.extractRenderState(graphics);
        }
    }

    //TODO - 26.4: Move things over to and implement this as appropriate
    @Override
    public final void extractWidgetRenderStateAfterItems(GuiGraphicsExtractor graphics) {
        extractElementRenderStateAfterItems(graphics);
        extractChildrenRenderStateAfterItems(graphics);
    }

    protected void extractElementRenderStateAfterItems(GuiGraphicsExtractor graphics) {
    }

    protected void extractChildrenRenderStateAfterItems(GuiGraphicsExtractor graphics) {
        for (MultiLayerRenderable child : children()) {
            child.extractWidgetRenderStateAfterItems(graphics);
        }
    }

    @Override
    public boolean hasRenderingAboveItems() {
        return children().stream().anyMatch(GuiElement::hasRenderingAboveItems);
    }

    @Override
    public int getLabelTextColor() {
        if (labelTextColor != null) {
            return labelTextColor;
        }
        return isActive() ? activeButtonTextColor() : inactiveButtonTextColor();
    }

    protected TooltipFlag getTooltipFlag() {
        return ClientTooltipFlag.of(Minecraft.getInstance().options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
    }

    @FunctionalInterface
    public interface IClickable<ELEMENT extends GuiElement> {

        //TODO: Can we make the element be a generic type? It might allow for making the implementations non-capturing
        boolean onClick(ELEMENT element, InputWithModifiers event, boolean isDoubleClick);
    }
}