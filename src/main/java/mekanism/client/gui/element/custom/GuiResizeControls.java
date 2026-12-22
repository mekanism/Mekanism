package mekanism.client.gui.element.custom;

import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;

public class GuiResizeControls extends GuiElement {

    private static final Tooltip COMPENSATE = TooltipUtils.create(MekanismLang.QIO_COMPENSATE_TOOLTIP);

    private final MekanismButton expandButton, shrinkButton;

    private int tooltipTicks;

    private static final Identifier MINUS = Mekanism.rl("button/minus");
    private static final Identifier PLUS = Mekanism.rl("button/plus");

    public <GUI extends IGuiWrapper & ResizeController> GuiResizeControls(GUI gui, int y) {
        super(gui, -26, y, 26, 40);
        expandButton = addChild(MekanismButton.iconBuilder(gui, event -> handleResize(ResizeType.EXPAND_Y, event.hasShiftDown()))
              .bounds(getRelativeX() + 4, getRelativeY() + 5, 19, 9)
              .icon(PLUS).build());
        shrinkButton = addChild(MekanismButton.iconBuilder(gui, event -> handleResize(ResizeType.SHRINK_Y, event.hasShiftDown()))
              .bounds(getRelativeX() + 4, getRelativeY() + 26, 19, 9)
              .icon(MINUS).build());
        updateButtonState();
    }

    @Override
    public void tick() {
        super.tick();
        if (tooltipTicks > 0) {
            tooltipTicks--;
        }
    }

    @Override
    protected void updateTooltip() {
        if (tooltipTicks > 0 && !expandButton.isActive()) {
            setTooltip(COMPENSATE);
        } else {
            clearTooltip();
        }
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiSideHolder.HOLDER_LEFT, getX(), getY(), width, height, SpecialColors.TAB_RESIZE_CONTROLS.argb());
        drawScaledScrollingString(graphics, MekanismLang.HEIGHT.translate(), getX(), getY() + 16, TextAlignment.CENTER, titleTextColor(), 4, false, 0.6F);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        super.onClick(event, isDoubleClick);
        if (!expandButton.isActive() && event.x() >= expandButton.getX() && event.x() < expandButton.getRight() && event.y() >= expandButton.getY() && event.y() < expandButton.getBottom()) {
            tooltipTicks = 5 * SharedConstants.TICKS_PER_SECOND;
        }
    }

    private boolean handleResize(ResizeType type, boolean adjustMax) {
        //Validate something didn't change and it still is actually a controller
        if (gui() instanceof ResizeController resizeHandler) {
            resizeHandler.resize(type, adjustMax);
            updateButtonState();
            return true;
        }
        return false;
    }

    private void updateButtonState() {
        int index = getIndex();
        expandButton.active = index < QIOItemViewerContainer.getSlotsYMax();
        shrinkButton.active = index > QIOItemViewerContainer.SLOTS_Y_MIN;
    }

    private int getIndex() {
        return MekanismConfig.client.qioItemViewerSlotsY.get();
    }

    public enum ResizeType {
        EXPAND_X,
        EXPAND_Y,
        SHRINK_X,
        SHRINK_Y;
    }

    @FunctionalInterface
    public interface ResizeController {

        void resize(ResizeType type, boolean adjustMax);
    }
}
