package mekanism.client.gui.element.slot;

import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.IMekanismWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;

public class WindowAwareSlotWidget extends SlotWidget {

    private final IGuiWrapper gui;

    public WindowAwareSlotWidget(IGuiWrapper gui, Slot slot, Minecraft minecraft, TooltipProvider tooltipProvider) {
        this.gui = gui;
        super(slot, minecraft, gui.getImageWidth(), gui.getLeftPos(), gui.getTopPos(), tooltipProvider);
    }

    public final IGuiWrapper gui() {
        return this.gui;
    }

    /// Override to ensure we also check that no window is blocking it
    @Override
    protected final boolean areCoordinatesInRectangle(double x, double y) {
        // overridden to prevent slot interactions when a GuiElement is blocking
        return super.areCoordinatesInRectangle(x, y) && noWindowBlocking(x, y);
    }

    protected boolean noWindowBlocking(double mouseX, double mouseY) {
        return this.gui.getWindowHovering() == null && overNoBlockingElements();
    }

    protected boolean overNoBlockingElements() {
        return GuiUtils.findChild(this.gui.children(), child -> child instanceof AbstractWidget widget && child instanceof IMekanismWidget && isBlockingElement(widget)) == null;
    }

    protected final boolean isBlockingElement(AbstractWidget element) {
        return element.isActive() && element.isHovered() && !(element instanceof GuiSlot);
    }
}