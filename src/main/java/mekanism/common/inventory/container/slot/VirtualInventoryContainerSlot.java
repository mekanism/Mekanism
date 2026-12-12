package mekanism.common.inventory.container.slot;

import java.util.function.IntSupplier;
import mekanism.common.inventory.container.IGUIWindow;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.slot.BasicInventorySlot;
import org.jspecify.annotations.Nullable;

public class VirtualInventoryContainerSlot extends InventoryContainerSlot implements IVirtualSlot {

    private final SelectedWindowData windowData;
    private IntSupplier xPositionSupplier = () -> x;
    private IntSupplier yPositionSupplier = () -> y;
    @Nullable
    private Object widget;
    @Nullable
    private IGUIWindow window;

    public VirtualInventoryContainerSlot(BasicInventorySlot slot, SelectedWindowData windowData, @Nullable SlotOverlay slotOverlay) {
        super(slot, 0, 0, ContainerSlotType.IGNORED, slotOverlay, null);
        this.windowData = windowData;
        //TODO - 26.4: Move this up to InventoryContainerSlot?
        if (slotOverlay != null) {
            setBackground(slotOverlay.getTexture());
        }
    }

    @Nullable
    @Override
    public IGUIWindow getLinkedWindow() {
        return window;
    }

    @Override
    public int getActualX() {
        return xPositionSupplier.getAsInt();
    }

    @Override
    public int getActualY() {
        return yPositionSupplier.getAsInt();
    }

    @Override
    public void updatePosition(@Nullable IGUIWindow window, IntSupplier xPositionSupplier, IntSupplier yPositionSupplier) {
        this.xPositionSupplier = xPositionSupplier;
        this.yPositionSupplier = yPositionSupplier;
        this.window = window;
    }

    @Override
    public void bindWidget(Object widget) {
        this.widget = widget;
    }

    @Nullable
    @Override
    public Object getSlotWidget() {
        return this.widget;
    }

    @Override
    public boolean exists(@Nullable SelectedWindowData windowData) {
        return this.windowData.equals(windowData);
    }
}