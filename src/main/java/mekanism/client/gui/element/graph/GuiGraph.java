package mekanism.client.gui.element.graph;

import java.util.Collection;
import mekanism.client.SpecialColors;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.MekanismWidget;
import mekanism.client.gui.element.PersistentWidget;
import mekanism.client.gui.element.graph.GuiGraph.GraphDataHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

public abstract class GuiGraph<COLLECTION extends Collection<?>, HANDLER extends GraphDataHandler> extends MekanismWidget implements PersistentWidget, Updatable {

    protected final COLLECTION graphData;
    protected final HANDLER dataHandler;

    @Nullable
    private Component lastInfo = null;
    @Nullable
    private Tooltip lastTooltip;
    @Nullable
    private ScreenRectangle cachedTooltipRect;

    private int hoveredIndex = -1;
    protected boolean fixedScale = false;

    protected GuiGraph(IGuiWrapper gui, int x, int y, int width, int height, COLLECTION graphData, HANDLER handler) {
        super(gui, x, y, width, height);
        this.graphData = graphData;
        this.dataHandler = handler;
    }

    /// Similar to [net.minecraft.client.gui.components.AbstractSelectionList#update(DeltaTracker)]
    @Override
    public void update(DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        //Safety check to make sure resources aren't being reloaded or some other overlay is being displayed
        //TODO: This check was copied from AbstractSelectionList, is it necessary?
        if (minecraft.gui.overlay() == null) {
            int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
            this.hoveredIndex = mouseX - getX();
        } else {
            this.hoveredIndex = -1;
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //Draw Black and border
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiInnerScreen.SCREEN, getX(), getY(), getWidth(), getHeight());
        //Draw the graph
        int size = graphData.size();
        int x = getX() + 1;
        int y = getY() + 1;
        int height = this.height - 2;
        for (int i = 0; i < size; i++) {
            int relativeHeight = getRelativeHeight(i, height);
            int xStart = x + i;
            int yStart = y + height - relativeHeight;
            GuiUtils.fill(graphics, xStart, yStart, 1, 1, SpecialColors.GRAPH_GRAPHED_VALUE.argb());
            GuiUtils.fill(graphics, xStart, yStart, 1, relativeHeight, ARGB.color(0.2F + 0.8F * i / size, SpecialColors.GRAPH_INTEGRAL.argb()));

            if (this.hoveredIndex == i && isHovered()) {
                GuiUtils.fill(graphics, xStart, y, 1, height, ARGB.color(0.5F, SpecialColors.GRAPH_HOVERED_COLUMN.argb()));
                GuiUtils.fill(graphics, xStart, yStart, 1, 1, SpecialColors.GRAPH_HOVERED_VALUE.argb());
            }
        }
    }

    protected abstract int getRelativeHeight(int index, int height);

    protected abstract Component getDataDisplay(int hoverIndex);

    @Override
    protected ScreenRectangle getTooltipRectangle() {
        return cachedTooltipRect == null ? super.getTooltipRectangle() : cachedTooltipRect;
    }

    @Override
    protected void updateTooltip() {
        if (hoveredIndex >= 0 && hoveredIndex < graphData.size()) {
            Component info = getDataDisplay(hoveredIndex);
            if (!info.equals(lastInfo)) {
                lastInfo = info;
                lastTooltip = Tooltip.create(info);
            }
            cachedTooltipRect = new ScreenRectangle(getX(), getGuiTop() + getRelativeY(), 1, getHeight());
        } else {
            lastInfo = null;
            lastTooltip = null;
            cachedTooltipRect = null;
        }
        setTooltip(lastTooltip);
    }

    public interface GraphDataHandler {
    }
}