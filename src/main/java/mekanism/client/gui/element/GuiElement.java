package mekanism.client.gui.element;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.client.render.IFancyFontRenderer;
import mekanism.common.Mekanism;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.FocusNavigationEvent.ArrowNavigation;
import net.minecraft.client.gui.navigation.FocusNavigationEvent.InitialFocus;
import net.minecraft.client.gui.navigation.FocusNavigationEvent.TabNavigation;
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
public abstract class GuiElement extends AbstractWidget implements IFancyFontRenderer, ContainerEventHandler, IMoveableWidget {

    public static final Identifier WARNING_BACKGROUND_TEXTURE = Mekanism.rl("warning_background");
    public static final Identifier WARNING_TEXTURE = Mekanism.rl("warning");
    public static final WidgetSprites DEFAULT_BUTTON_BACKGROUND = createButtonBackground(Mekanism.rl("button"));
    public static final WidgetSprites DIGITAL_BUTTON_BACKGROUND = createButtonBackground(Mekanism.rl("button_digital"));

    private static WidgetSprites createButtonBackground(Identifier base) {
        return new WidgetSprites(base, base.withSuffix("_inactive"), base.withSuffix("_focus"));
    }

    private final List<GuiElement> children = new ArrayList<>();
    /// Children that don't get drawn or checked for beyond transferring data. This is mainly a helper to make it easier to update positioning information of background
    /// helpers.
    private final List<GuiElement> positionOnlyChildren = new ArrayList<>();
    private final List<Updatable> updatables = new ArrayList<>();

    private IGuiWrapper gui;
    private int relativeX;
    private int relativeY;
    public boolean isOverlay;

    @Nullable
    private GuiElement focused;
    private boolean isDragging;

    public GuiElement(IGuiWrapper gui, int x, int y, int width, int height) {
        this(gui, x, y, width, height, CommonComponents.EMPTY);
    }

    public GuiElement(IGuiWrapper gui, int x, int y, int width, int height, Component text) {
        this.relativeX = x;
        this.relativeY = y;
        this.gui = gui;
        super(gui.getLeftPos() + x, gui.getTopPos() + y, width, height, text);
    }

    //TODO - 26.4: Try to add support for this
    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        //TODO: See GuiMekanism#addRenderableWidget for more details, and also figure out how to make this properly support nested narratables
        // as some of our GuiElements have sub GuiElements and those are the ones we actually would want to narrate
    }

    public GuiElement setTooltip(ILangEntry langEntry) {
        setTooltip(TooltipUtils.create(langEntry));
        return this;
    }

    /// Perform pre [#extractRenderState] tasks like update visibility.
    ///
    /// Only works under [GuiMekanism]
    ///
    /// This exists because [AbstractWidget#extractRenderState(GuiGraphicsExtractor)] is final
    @Deprecated(forRemoval = true)//TODO - 26.4: Get rid of this
    public void updateBeforeExtract() {
    }

    protected void clearTooltip() {
        setTooltip((Tooltip) null);
    }

    @Override
    public final int getRelativeX() {
        return relativeX;
    }

    @Override
    public final int getRelativeY() {
        return relativeY;
    }

    @Override
    public final void updateRelativePositions(int relativeX, int relativeY) {
        this.relativeX = relativeX;
        this.relativeY = relativeY;
    }

    @Override
    public final void transferToNewGuiInternal(IGuiWrapper gui) {
        this.gui = gui;
        for (GuiElement guiElement : children()) {
            guiElement.transferToNewGuiInternal(gui);
        }
        //Transfer position only children as well
        for (GuiElement child : positionOnlyChildren) {
            child.transferToNewGuiInternal(gui);
        }
    }

    protected <ELEMENT extends GuiElement> ELEMENT addChild(ELEMENT element) {
        children.add(element);
        if (element instanceof Updatable updatable) {
            updatables.add(updatable);
        }
        if (isOverlay) {
            element.isOverlay = true;
        }
        return element;
    }

    protected <ELEMENT extends GuiElement> ELEMENT addPositionOnlyChild(ELEMENT element) {
        positionOnlyChildren.add(element);
        return element;
    }

    @Override
    public final IGuiWrapper gui() {
        return gui;
    }

    public final int getGuiLeft() {
        return gui.getLeftPos();
    }

    public final int getGuiTop() {
        return gui.getTopPos();
    }

    public final int getGuiWidth() {
        return gui.getImageWidth();
    }

    public final int getGuiHeight() {
        return gui.getImageHeight();
    }

    @Override
    public final List<GuiElement> children() {
        return children;
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> consumer) {
        super.visitWidgets(consumer);
        for (GuiElement child : children()) {
            child.visitWidgets(consumer);
        }
    }

    @Override
    public void resize(int prevLeft, int prevTop, int left, int top) {
        IMoveableWidget.super.resize(prevLeft, prevTop, left, top);
        for (GuiElement guiElement : children()) {
            guiElement.resize(prevLeft, prevTop, left, top);
        }
        for (GuiElement child : positionOnlyChildren) {
            child.resize(prevLeft, prevTop, left, top);
        }
    }

    public final boolean childrenContainsElement(Predicate<GuiElement> checker) {
        for (GuiElement child : children()) {
            if (checker.test(child) || child.childrenContainsElement(checker)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void move(int changeX, int changeY) {
        IMoveableWidget.super.move(changeX, changeY);
        for (GuiElement child : children()) {
            child.move(changeX, changeY);
        }
        for (GuiElement child : positionOnlyChildren) {
            child.move(changeX, changeY);
        }
    }

    public void onWindowClose() {
        for (GuiElement child : children()) {
            child.onWindowClose();
        }
    }

    public boolean hasPersistentData() {
        return children().stream().anyMatch(GuiElement::hasPersistentData);
    }

    public void syncFrom(GuiElement element) {
        int numChildren = children().size();
        if (numChildren > 0) {
            for (int i = 0; i < element.children().size(); i++) {
                GuiElement prevChild = element.children().get(i);
                if (prevChild.hasPersistentData() && i < numChildren) {
                    GuiElement child = children().get(i);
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

    //TODO - 26.4: Re-evaluate if we should just make GuiElement implement Updatable, or how we should handle it.
    // This default exists for gui windows and other things that may be updatable and have children that are updatable
    public void update(DeltaTracker deltaTracker) {
        for (Updatable updatable : this.updatables) {
            updatable.update(deltaTracker);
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
    @Deprecated(forRemoval = true)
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
            tooltip.refreshTooltipForNextRenderPass(graphics, graphics.mouseX(), graphics.mouseY(), isHovered(), isFocused(), getTooltipRectangle());
        }
    }

    @Override
    public final boolean isDragging() {
        return this.isDragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.isDragging = dragging;
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        return Optional.ofNullable(GuiUtils.findChild(children(), mouseX, mouseY, AbstractWidget::isMouseOver));
    }

    @Nullable
    @Override
    public GuiElement getFocused() {
        return this.focused;
    }

    @Override
    public boolean isFocused() {
        return super.isFocused() || getFocused() != null;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (this.focused != null) {
            this.focused.setFocused(false);
        }
        if (listener instanceof GuiElement child) {
            child.setFocused(true);
            this.focused = child;
        } else {
            this.focused = null;
        }
    }

    private void clearFocus() {
        //Copy of Screen#clearFocus
        // We use super's getFocusPath so that we don't change the focus of this element
        ComponentPath path = ContainerEventHandler.super.getCurrentFocusPath();
        if (path != null) {
            path.applyFocus(false);
        }
    }

    @Nullable
    @Override
    public ComponentPath getCurrentFocusPath() {
        GuiElement currentFocus = getFocused();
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
        if (!this.active || !this.isVisible()) {
            //If we aren't active or aren't visible, don't check if we can be the next focus path
            return null;
        }
        if (!isFocused()) {
            return switch (event) {
                case ArrowNavigation _ when supportsArrowNavigation() -> ComponentPath.leaf(this);
                case TabNavigation _ when supportsTabNavigation() -> ComponentPath.leaf(this);
                case InitialFocus _ -> ComponentPath.leaf(this);
                default -> ContainerEventHandler.super.nextFocusPath(event);
            };
        }
        return ContainerEventHandler.super.nextFocusPath(event);
    }

    protected boolean supportsTabNavigation() {
        //TODO: Support navigation (both tab and arrow) for more elements
        return false;
    }

    protected boolean supportsArrowNavigation() {
        return false;
    }

    //TODO - 1.20: Do we want things like the merged bars/gauges to have setFocused also mark the "children" as focused?
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        GuiElement clickedChild = GuiUtils.findChild(children(), event, isDoubleClick, GuiElement::mouseClicked);
        //Note: This setFocused call is outside the clickedChild find, so that if we couldn't find one
        // then we un-focus whatever child is currently focused
        if (clickedChild != null) {
            setFocused(clickedChild);
            return true;
        } else if (!children().isEmpty()) {
            //If we can't find a child, but we do have some, allow clearing whatever focus we currently have
            //TODO - 26.4: Re-evaluate this clear call, vanilla doesn't seem to do that?
            clearFocus();
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return GuiUtils.checkChildren(children(), event, GuiElement::keyPressed) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return GuiUtils.checkChildrenChar(children(), event, GuiElement::charTyped) || super.charTyped(event);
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
        for (GuiElement element : children()) {
            element.onRelease(event);
        }
        super.onRelease(event);
    }

    @Override
    public final Font font() {
        return gui.font();
    }

    @Override
    public final int getImageWidth() {
        return getWidth();
    }

    /// Override to ensure we also check that no window is blocking it
    @Override
    protected final boolean areCoordinatesInRectangle(double x, double y) {
        boolean inRectangle = areCoordinatesOverElement(x, y);
        if (!inRectangle) {
            inRectangle = GuiUtils.checkChildren(children(), x, y, GuiElement::areChildCoordinatesInRectangle);
        }
        return inRectangle && hasNoOverlappingWindow(x, y);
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

    protected boolean hasNoOverlappingWindow(double x, double y) {
        //If the mouse is over this element, check if there is a window that would intercept the mouse
        GuiWindow window = gui.getWindowHovering(x, y);
        //If there is and this element is not part of that window, then mark that our mouse is not over the element
        return window == null || window.childrenContainsElement(e -> e == this);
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
        for (GuiElement child : children()) {
            child.extractRenderState(graphics);
        }
    }

    //TODO - 26.4: Move things over to and implement this as appropriate
    public final void extractWidgetRenderStateAfterItems(GuiGraphicsExtractor graphics) {
        extractElementRenderStateAfterItems(graphics);
        extractChildrenRenderStateAfterItems(graphics);
    }

    protected void extractElementRenderStateAfterItems(GuiGraphicsExtractor graphics) {
    }

    protected void extractChildrenRenderStateAfterItems(GuiGraphicsExtractor graphics) {
        for (GuiElement child : children()) {
            child.extractWidgetRenderStateAfterItems(graphics);
        }
    }

    public boolean hasRenderingAboveItems() {
        return children().stream().anyMatch(GuiElement::hasRenderingAboveItems);
    }

    @Override
    public int getLabelTextColor() {
        if (labelTextColor != null) {
            return labelTextColor;
        }
        return this.active ? activeButtonTextColor() : inactiveButtonTextColor();
    }

    protected TooltipFlag getTooltipFlag() {
        return ClientTooltipFlag.of(Minecraft.getInstance().options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
    }

    @Override
    public long getTimeOpened() {
        return gui.getTimeOpened();
    }

    @FunctionalInterface
    public interface IClickable {

        //TODO: Can we make the element be a generic type? It might allow for making the implementations non-capturing
        boolean onClick(GuiElement element, InputWithModifiers event, boolean isDoubleClick);
    }
}