package mekanism.common.inventory.container.slot;

import java.util.function.IntSupplier;
import mekanism.client.gui.element.slot.VirtualSlotWidget;
import mekanism.common.inventory.container.IGUIWindow;
import org.jspecify.annotations.Nullable;

public interface IVirtualSlot {

    @Nullable
    IGUIWindow getLinkedWindow();

    int getActualX();

    int getActualY();

    void updatePosition(@Nullable IGUIWindow window, IntSupplier xPositionSupplier, IntSupplier yPositionSupplier);

    default boolean canRenderStack() {
        return true;
    }

    /// Should be an instance of [VirtualSlotWidget]. Typed to an object to not have this crash the server.
    void bindWidget(Object widget);

    /// Should be an instance of [VirtualSlotWidget]. Typed to an object to not have this crash the server.
    @Nullable
    Object getSlotWidget();
}