package mekanism.client.gui.element.scroll;

import java.util.List;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public abstract class GuiInstallableScrollList<TYPE> extends GuiScrollList implements Updatable {

    public static final Identifier BASE = Mekanism.rl("list/base");
    public static final Identifier HOVERED = Mekanism.rl("list/hovered");
    public static final Identifier SELECTED = Mekanism.rl("list/selected");
    private static final Identifier BASE_SLOT = Mekanism.rl("list/slot");
    private static final Identifier HOVERED_SLOT = Mekanism.rl("list/slot_hovered");
    private static final Identifier SELECTED_SLOT = Mekanism.rl("list/slot_selected");

    protected int hoveredIndex = -1;
    @Nullable
    protected TYPE selectedType;
    @Nullable
    protected ScreenRectangle cachedTooltipRect;

    protected GuiInstallableScrollList(IGuiWrapper gui, int x, int y, int width, int height, Identifier background) {
        super(gui, x, y, width, height, 12, background);
    }

    protected abstract List<TYPE> getCurrentInstalled();

    protected abstract void drawName(GuiGraphicsExtractor graphics, TYPE type, int multipliedElement);

    protected abstract ItemStack getRenderStack(TYPE type);

    @Nullable
    public TYPE getSelection() {
        return selectedType;
    }

    @Override
    public boolean hasSelection() {
        return selectedType != null;
    }

    @Override
    protected int getMaxElements() {
        return getCurrentInstalled().size();
    }

    @Override
    protected void setSelected(int index) {
        if (index >= 0) {
            List<TYPE> currentInstalled = getCurrentInstalled();
            if (index < currentInstalled.size()) {
                setSelected(currentInstalled.get(index));
            }
        }
    }

    protected abstract void setSelected(@Nullable TYPE newType);

    @Override
    public void clearSelection() {
        setSelected(null);
    }

    /// Similar to [net.minecraft.client.gui.components.AbstractSelectionList#update(DeltaTracker)]
    @Override
    public void update(DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        //Safety check to make sure resources aren't being reloaded or some other overlay is being displayed
        //TODO: This check was copied from AbstractSelectionList, is it necessary?
        if (minecraft.gui.overlay() == null) {
            int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
            if (mouseX >= getX() + 1 && mouseX < getX() + barXShift - 1) {
                int mouseY = (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
                int index = (mouseY - getY() - 1) / elementHeight;
                if (index >= 0) {
                    this.hoveredIndex = index;
                    return;
                }
            }
        }
        this.hoveredIndex = -1;
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        int currentSelection = getCurrentSelection();
        List<TYPE> currentInstalled = getCurrentInstalled();
        int max = Math.min(getFocusedElements(), currentInstalled.size());
        for (int i = 0; i < max; i++) {
            drawName(graphics, currentInstalled.get(currentSelection + i), 3 + i * elementHeight);
        }
    }

    protected void drawNameText(GuiGraphicsExtractor graphics, int y, Component name, int color, float scale) {
        drawScaledScrollingString(graphics, name, getX() + 13, getY() + y, TextAlignment.LEFT, color, barXShift - 16, 0, false, scale);
    }

    @Override
    protected ScreenRectangle getTooltipRectangle() {
        return cachedTooltipRect == null ? super.getTooltipRectangle() : cachedTooltipRect;
    }

    protected int getColor(TYPE type) {
        return CommonColors.WHITE;
    }

    @Override
    public void renderElements(GuiGraphicsExtractor graphics) {
        //Draw elements
        List<TYPE> currentInstalled = getCurrentInstalled();
        int currentSelection = getCurrentSelection();
        int max = Math.min(getFocusedElements(), currentInstalled.size());
        for (int i = 0; i < max; i++) {
            TYPE type = currentInstalled.get(currentSelection + i);
            Identifier texture;
            Identifier slotTexture;
            if (type == getSelection()) {
                texture = SELECTED;
                slotTexture = SELECTED_SLOT;
            } else if (i == this.hoveredIndex) {
                texture = HOVERED;
                slotTexture = HOVERED_SLOT;
            } else {
                texture = BASE;
                slotTexture = BASE_SLOT;
            }
            int color = getColor(type);
            int targetX = getX() + 1;
            int targetY = getY() + 1 + i * elementHeight;
            graphics.blitSprite(GuiPipeline.TEXTURED, texture, targetX, targetY, width - 8, elementHeight, color);
            graphics.blitSprite(GuiPipeline.TEXTURED, slotTexture, targetX + 1, targetY + 1, 10, 10, color);
            gui().renderItem(graphics, getRenderStack(type), getX() + 3, getY() + 3 + i * elementHeight, 0.5F);
        }
    }
}