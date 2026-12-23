package mekanism.client.gui.element.slot;

import java.util.Optional;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.inventory.container.IGUIWindow;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;

public class GuiVirtualSlot extends GuiSlot {

    @Nullable
    private final VirtualInventoryContainerSlot virtualSlot;
    @Nullable
    private VirtualSlotWidget<?> virtualSlotWidget;

    public GuiVirtualSlot(@Nullable IGUIWindow window, SlotType type, IGuiWrapper gui, int x, int y, @Nullable VirtualInventoryContainerSlot containerSlot) {
        super(type, gui, x, y);
        this.virtualSlot = containerSlot;
        if (containerSlot != null) {
            this.virtualSlot.updatePosition(window, () -> getRelativeX() + 1, () -> getRelativeY() + 1);
        }
        updateVirtualWidget();
    }

    private void updateVirtualWidget() {
        if (this.virtualSlot != null && this.virtualSlot.getSlotWidget() instanceof VirtualSlotWidget<?> widget) {
            //Should always be true
            this.virtualSlotWidget = widget;
        } else {
            this.virtualSlotWidget = null;
        }
    }

    public boolean isElementForSlot(IVirtualSlot virtualSlot) {
        return this.virtualSlot == virtualSlot;
    }

    @Override
    protected void drawContents(GuiGraphicsExtractor graphics) {
        if (!tryDrawGhost(graphics) && virtualSlotWidget != null) {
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

    @Override
    public void resize(int prevLeft, int prevTop, int left, int top) {
        super.resize(prevLeft, prevTop, left, top);
        updateVirtualWidget();
    }
}