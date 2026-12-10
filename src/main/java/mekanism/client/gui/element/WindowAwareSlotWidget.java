package mekanism.client.gui.element;

import mekanism.client.gui.IGuiWrapper;
import net.minecraft.client.Minecraft;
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

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        // overridden to prevent slot interactions when a GuiElement is blocking
        return super.isMouseOver(mouseX, mouseY) && noWindowBlocking(mouseX, mouseY);
    }

    protected boolean noWindowBlocking(double mouseX, double mouseY) {
        return this.gui.getWindowHovering(mouseX, mouseY) == null && this.gui.overNoButtons(null, mouseX, mouseY);
    }
}