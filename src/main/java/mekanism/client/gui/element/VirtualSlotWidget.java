package mekanism.client.gui.element;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.slot.GuiVirtualSlot;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.Slot;

//TODO - 26.4: Heavily re-evaluate this class/make sure nothing has gotten broken
//TODO - 26.4: How does SlotGroup handle when this widget isn't "available"? And also check various vanilla calls to the slot method
public class VirtualSlotWidget<SLOT extends Slot & IVirtualSlot> extends WindowAwareSlotWidget {

    public VirtualSlotWidget(IGuiWrapper gui, SLOT slot, Minecraft minecraft, TooltipProvider tooltipProvider) {
        super(gui, slot, minecraft, tooltipProvider);
    }

    @Override
    public final int getX() {
        return slot().getActualX() + gui().getLeftPos() - 1;
    }

    @Override
    public final int getY() {
        return slot().getActualY() + gui().getTopPos() - 1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public SLOT slot() {
        return (SLOT) super.slot();
    }

    @Override
    public boolean isActive() {
        //Virtual slots need special handling to allow for matching them to the window they may be attached to
        // A virtual slot is only considered as available if it is linked to the window, and the window hasn't been closed
        return super.isActive() && slot().getLinkedWindow() instanceof GuiWindow linkedWindow && gui().hasWindow(linkedWindow);
    }

    @Override
    protected boolean noWindowBlocking(double mouseX, double mouseY) {
        GuiWindow window = gui().getWindowHovering(mouseX, mouseY);
        if (window == null) {
            return gui().overNoButtons(null, mouseX, mouseY);
        }
        //If we are hovering over a window, check if the virtual slot is a child of the window
        for (GuiElement child : window.children()) {
            if (child instanceof GuiVirtualSlot v && v.isElementForSlot(slot())) {
                return gui().overNoButtons(window, mouseX, mouseY);
            }
        }
        return false;
    }
}