package mekanism.client.gui.element;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.MultiLayerRenderable;
import mekanism.client.gui.element.moveable.IMoveableContainerWidget;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jspecify.annotations.Nullable;

//Note: We don't just extend AbstractContainerWidget as we want to be able to reference default implementations of AbstractWidget
//TODO - 26.4: Do we want to extend AbstractContainerWidget instead? I don't think we necessarily have any things unless they are scrolling related that the above comment pertains to
// or is it the default implementations for mouse click/release etc that AbstractContainerWidget redirects?
public abstract class GuiElement extends MekanismWidget implements ContainerEventHandler, IMoveableContainerWidget, MultiLayerRenderable, PersistentWidget {

    private final List<MekanismWidget> children = new ArrayList<>();

    @Nullable
    private GuiEventListener focused;
    private boolean isDragging;

    public GuiElement(IGuiWrapper gui, int x, int y, int width, int height) {
        super(gui, x, y, width, height);
    }

    public GuiElement(IGuiWrapper gui, int x, int y, int width, int height, Component text) {
        super(gui, x, y, width, height, text);
    }

    protected <ELEMENT extends MekanismWidget> ELEMENT addChild(ELEMENT element) {
        children.add(element);
        element.moveableWidgetPositioning().inheritParentWindow(moveableWidgetPositioning());
        return element;
    }

    @Override
    public final List<MekanismWidget> children() {
        return children;
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> consumer) {
        super.visitWidgets(consumer);
        for (LayoutElement child : children()) {
            child.visitWidgets(consumer);
        }
    }

    @Override
    public boolean hasPersistentData() {
        return children().stream().anyMatch(child -> child instanceof PersistentWidget persistentWidget && persistentWidget.hasPersistentData());
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        int numChildren = children().size();
        GuiElement element = (GuiElement) oldWidget;
        if (numChildren > 0) {
            for (int i = 0; i < element.children().size(); i++) {
                if (element.children().get(i) instanceof PersistentWidget prevChild && prevChild.hasPersistentData() && i < numChildren) {
                    MekanismWidget child = children().get(i);
                    // we're forced to assume that the children list is the same before and after the resize.
                    // for verification, we run a lightweight class equality check
                    if (child.getClass() == prevChild.getClass()) {
                        ((PersistentWidget) child).syncFrom(prevChild);
                    }
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        for (MekanismWidget child : children()) {
            child.tick();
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
        if (currentFocus == null) {
            return super.getCurrentFocusPath();
        }
        return ComponentPath.path(this, currentFocus.getCurrentFocusPath());
    }

    @Nullable
    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        if (!isActive()) {
            return null;
        }
        ComponentPath nextPath = ContainerEventHandler.super.nextFocusPath(event);
        return nextPath == null ? super.nextFocusPath(event) : nextPath;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        //TODO - 26.4: Re-evaluate this impl
        boolean clicked = ContainerEventHandler.super.mouseClicked(event, isDoubleClick);
        return clicked || super.mouseClicked(event, isDoubleClick);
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
    public void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        //TODO - 1.20.4: For this and onRelease etc do we want to somewhat do something like ContainerEventHandler does
        // where it only does the focused element?
        for (MekanismWidget element : children()) {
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
    @MustBeInvokedByOverriders
    protected boolean areCoordinatesInRectangleBasic(double x, double y) {
        return super.areCoordinatesInRectangleBasic(x, y) || GuiUtils.checkChildren(children(), x, y, MekanismWidget::areCoordinatesInRectangleBasic);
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
        for (MekanismWidget child : children()) {
            if (child instanceof MultiLayerRenderable renderable) {
                renderable.extractWidgetRenderStateAfterItems(graphics);
            }
        }
    }

    @Override
    public boolean hasRenderingAboveItems() {
        return children().stream().anyMatch(child -> child instanceof MultiLayerRenderable renderable && renderable.hasRenderingAboveItems());
    }
}