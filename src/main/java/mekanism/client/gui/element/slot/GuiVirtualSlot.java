package mekanism.client.gui.element.slot;

import java.util.Optional;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.inventory.container.IGUIWindow;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: Figure out and get virtual slots working again
public class GuiVirtualSlot extends GuiSlot {

    @Nullable
    private IVirtualSlot virtualSlot;
    @Nullable
    private VirtualSlotWidget<?> virtualSlotWidget;

    public GuiVirtualSlot(@Nullable IGUIWindow window, SlotType type, IGuiWrapper gui, int x, int y, @Nullable VirtualInventoryContainerSlot containerSlot) {
        this(type, gui, x, y);
        if (containerSlot != null) {
            this.virtualSlot = containerSlot;
            this.virtualSlot.updatePosition(window, () -> getRelativeX() + 1, () -> getRelativeY() + 1);
            if (this.virtualSlot.getSlotWidget() instanceof VirtualSlotWidget<?> widget) {
                //Should always be true
                this.virtualSlotWidget = widget;
            } else {
                this.virtualSlotWidget = null;
            }
        }
    }

    public GuiVirtualSlot(SlotType type, IGuiWrapper gui, int x, int y) {
        super(type, gui, x, y);
        //Virtual slots need to render the hovered overlay as they don't let vanilla render it
        setRenderHover(true);
    }

    public boolean isElementForSlot(IVirtualSlot virtualSlot) {
        return this.virtualSlot == virtualSlot;
    }

    @Override
    protected void drawContents(GuiGraphicsExtractor graphics) {
        if (!tryDrawGhost(graphics) && virtualSlotWidget != null) {
            //TODO - 26.4: This doesn't work right for rendering splitting stacks.
            // The slots also seem to capture the window's focus when trying to split stacks and try to move the window around
            virtualSlotWidget.extractVirtualWidgetRenderState(graphics);
        }
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        Optional<?> ingredient = super.getIngredient(mouseX, mouseY);
        if (ingredient.isPresent() || virtualSlotWidget == null) {
            return ingredient;
        }
        //Note: We can get away with just using the stack to render
        return Optional.of(virtualSlotWidget.getStackToRender());
    }
}