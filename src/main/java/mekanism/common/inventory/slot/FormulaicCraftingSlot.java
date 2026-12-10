package mekanism.common.inventory.slot;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

public class FormulaicCraftingSlot extends BasicInventorySlot {

    public static FormulaicCraftingSlot at(BooleanSupplier autoModeSupplier, @Nullable IContentsListener listener, int x, int y) {
        Objects.requireNonNull(autoModeSupplier, "Auto mode supplier cannot be null");
        return new FormulaicCraftingSlot(autoModeSupplier, listener, x, y);
    }

    private FormulaicCraftingSlot(BooleanSupplier autoModeSupplier, @Nullable IContentsListener listener, int x, int y) {
        super(ConstantPredicates.alwaysTrueBi(), (_, automationType) -> automationType.isInternal() || !autoModeSupplier.getAsBoolean(),
              ConstantPredicates.alwaysTrue(), null, null, listener, x, y, Slot.Section.INPUT);
        setSlotType(ContainerSlotType.VALIDITY);
    }
}