package mekanism.client.gui.element.window;

import java.util.function.Consumer;
import java.util.function.Supplier;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.moveable.IMoveableWidget;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.IEmptyContainer;
import mekanism.common.inventory.container.IGUIWindow;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.container.SelectedWindowData.WindowPosition;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import mekanism.common.lib.Color;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

public class GuiWindow extends GuiElement implements IGUIWindow, Updatable {

    private static final Color OVERLAY_COLOR = Color.rgbai(60, 60, 60, 128);
    private static final Identifier PINNED = Mekanism.rl("button/pinned");
    private static final Identifier UNPINNED = Mekanism.rl("button/unpinned");
    private static final int PIN_WIDTH = 16;

    private final SelectedWindowData windowData;
    private boolean movingWindow;
    private double dragX, dragY;
    private int prevDX, prevDY;
    private boolean pinned;

    @Nullable
    private Consumer<GuiWindow> closeListener;
    @Nullable
    private Consumer<GuiWindow> reattachListener;
    private final long msOpened;

    protected InteractionStrategy interactionStrategy = InteractionStrategy.CONTAINER;

    private static int getGuiScaledWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    private static int getGuiScaledHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    private static int calculateTarget(int lastPosition, int start, int guiSize, int size, int scaledSize) {
        if (lastPosition == Integer.MAX_VALUE) {
            return (guiSize - size) / 2;
        } else if (start + lastPosition < 0) {
            //If our position would be off the screen, then we shift it to as close as we can go
            return -start;
        } else if (start + lastPosition + size > scaledSize) {
            //If our window's end would be off the screen shift it to be as close as we can go
            return scaledSize - start - size;
        }
        return lastPosition;
    }

    public GuiWindow(IGuiWrapper gui, int width, int height, WindowType windowType) {
        this(gui, width, height, windowType == WindowType.UNSPECIFIED ? SelectedWindowData.UNSPECIFIED : new SelectedWindowData(windowType));
    }

    public GuiWindow(IGuiWrapper gui, int width, int height, SelectedWindowData windowData) {
        WindowPosition lastPosition = windowData.getLastPosition();
        int targetX = calculateTarget(lastPosition.x(), gui.getLeftPos(), gui.getImageWidth(), width, getGuiScaledWidth());
        int targetY = calculateTarget(lastPosition.y(), gui.getTopPos(), gui.getImageHeight(), height, getGuiScaledHeight());
        this.pinned = lastPosition.pinned();
        this.windowData = windowData;
        super(gui, targetX, targetY, width, height);
        moveableWidgetPositioning().setParentWindow(this);
        active = true;
        msOpened = Util.getMillis();
        if (!isFocusOverlay()) {
            addCloseButton();
            if (canPin()) {
                addChild(MekanismButton.iconBuilder(gui, _ -> togglePinned())
                      .bounds(getRelativeX() + 16, getRelativeY() + 6, PIN_WIDTH, 8)
                      .toggleIcon(this::isPinned, UNPINNED, PINNED)
                      .toggleTooltip(this::isPinned, MekanismLang.UNPIN, MekanismLang.PIN)
                      .build());
            }
        }
    }

    @Override
    public long getTimeOpened() {
        return msOpened;
    }

    public void onFocusLost() {
    }

    public void onFocused() {
        gui().setSelectedWindow(windowData);
    }

    protected void addCloseButton() {
        addChild(MekanismButton.closeButton(this));
    }

    public final InteractionStrategy getInteractionStrategy() {
        return interactionStrategy;
    }

    public ClickProcessing mouseClickedPre(MouseButtonEvent event, boolean isDoubleClick) {
        if (isHovered() || interactionStrategy.allowAll()) {
            //Allow the click to continue normal handling
            return ClickProcessing.CONTINUE;
        } else if (interactionStrategy.allowContainer()) {
            if (gui() instanceof GuiMekanism<?> gui) {
                AbstractContainerMenu c = gui.getMenu();
                if (!(c instanceof IEmptyContainer)) {
                    // allow interaction with slots
                    if (event.x() >= getGuiLeft() && event.x() < getGuiRight() && event.y() >= getGuiBottom() - 90 && event.y() < getGuiBottom()) {
                        //Over slots, allow normal processing to occur
                        return ClickProcessing.CONTINUE;
                    }
                }
            }
        }
        //If we don't allow interacting with anything, and we aren't hovering the window itself, so consume the click
        return ClickProcessing.CONSUME;
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        //Note: We already blocked out the case of interaction strategy in pre
        if (super.mouseClicked(event, isDoubleClick)) {
            gui().changeFocusedWindow(this);
            return true;
        }
        return false;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        super.onClick(event, doubleClick);
        // drag 'safe area'
        if (event.y() < getY() + 18) {
            setDragging(true);
            movingWindow = true;
            dragX = event.x();
            dragY = event.y();
            prevDX = 0;
            prevDY = 0;
        } else {
            movingWindow = false;
        }
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (focused) {
            gui().changeFocusedWindow(this);
        }
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        super.onDrag(event, deltaX, deltaY);
        if (movingWindow && getFocused() == null) {
            int newDX = (int) Math.round(event.x() - dragX), newDY = (int) Math.round(event.y() - dragY);
            int changeX = Math.clamp(newDX - prevDX, -getX(), getGuiScaledWidth() - getRight());
            int changeY = Math.clamp(newDY - prevDY, -getY(), getGuiScaledHeight() - getBottom());
            prevDX = newDX;
            prevDY = newDY;
            move(changeX, changeY);
        }
    }

    @Override
    public void update(DeltaTracker deltaTracker) {
        for (AbstractWidget child : children()) {
            if (child instanceof Updatable updatable) {
                updatable.update(deltaTracker);
            }
        }
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        if (isFocusOverlay()) {
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), OVERLAY_COLOR.argb());
        } else {
            graphics.blitSprite(GuiPipeline.TEXTURED, GuiMekanism.SHADOW, getX() - 3, getY() - 3, width + 6, height + 6, ARGB.color(0.75F, CommonColors.WHITE));
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiMekanism.BASE_BACKGROUND_SLICE, getX(), getY(), getWidth(), getHeight());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        if (event.isEscape() && !isPinned()) {
            close();
            return true;
        }
        return false;
    }

    public void setListenerTab(Supplier<? extends AbstractWidget> elementSupplier) {
        setTabListeners(_ -> elementSupplier.get().active = true, _ -> elementSupplier.get().active = false);
    }

    public void setTabListeners(Consumer<GuiWindow> closeListener, Consumer<GuiWindow> reattachListener) {
        this.closeListener = closeListener;
        this.reattachListener = reattachListener;
    }

    @Override
    public void resize(int prevLeft, int prevTop, int left, int top) {
        super.resize(prevLeft, prevTop, left, top);
        if (reattachListener != null) {
            reattachListener.accept(this);
        }
    }

    public void renderBlur(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiMekanism.BLUR, getX(), getY(), width, height, ARGB.color(0.3F, CommonColors.WHITE));
    }

    public void togglePinned() {
        pinned = !pinned;
    }

    public boolean isPinned() {
        return pinned;
    }

    public final void close(InputWithModifiers event) {
        close();
    }

    public void close() {
        gui().removeWindow(this);
        for (AbstractWidget child : children()) {
            ((IMoveableWidget) child).onWindowClose();
        }
        if (closeListener != null) {
            closeListener.accept(this);
        }
        //Only save new position when we are finally closing a specific window
        windowData.updateLastPosition(getRelativeX(), getRelativeY(), pinned);
    }

    protected boolean isFocusOverlay() {
        return false;
    }

    @Override
    protected boolean areCoordinatesOverElement(double mouseX, double mouseY) {
        //If this is a focus overlay, treat all positions as being for this window
        return isFocusOverlay() || super.areCoordinatesOverElement(mouseX, mouseY);
    }

    @Override
    public void drawTitleText(GuiGraphicsExtractor graphics, Component text, int x, int y) {
        if (isFocusOverlay()) {
            super.drawTitleText(graphics, text, x, y);
        } else {
            //Adjust spacing for close button and any other buttons like side config's auto eject
            drawTitleTextTextWithOffset(graphics, text, x + getTitlePadStart(), y, getX() + getImageWidth() - getTitlePadEnd());
        }
    }

    /// @apiNote Only used if not a [#isFocusOverlay()]
    protected int getTitlePadStart() {
        if (canPin()) {
            return 14 + PIN_WIDTH;
        }
        return 12;
    }

    /// @apiNote Only used if not a [#isFocusOverlay()]
    protected int getTitlePadEnd() {
        return 0;
    }

    protected boolean canPin() {
        return windowData.type().canPin();
    }

    public enum ClickProcessing {
        CONTINUE,
        CONSUME,
        SUCCESS
    }

    public enum InteractionStrategy {
        NONE,
        CONTAINER,
        ALL;

        public boolean allowContainer() {
            return this != NONE;
        }

        public boolean allowAll() {
            return this == ALL;
        }
    }
}
