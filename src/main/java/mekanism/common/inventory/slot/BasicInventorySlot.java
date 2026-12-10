package mekanism.common.inventory.slot;

import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.inventory.access.InventorySlotItemAccess;
import mekanism.api.resource.BasicResourceContainer;
import mekanism.api.transaction.RateLimitTracker;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.warning.ISupportsWarning;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

//TODO: Should we make some sort of "ITickableSlot" or something that lets us tick a bunch of slots at once instead of having to manually call the relevant methods
///Semi similar to Neo's new [net.neoforged.neoforge.transfer.item.ItemStackResourceHandler]
public class BasicInventorySlot extends BasicResourceContainer<ItemResource> implements IInventorySlot {

    public static final Supplier<@Nullable Level> NO_LEVEL = () -> null;

    public static BasicInventorySlot at(@Nullable IContentsListener listener, int x, int y, Slot.@Nullable Section section) {
        return at(ConstantPredicates.alwaysTrue(), listener, x, y, section);
    }

    public static BasicInventorySlot at(Predicate<ItemResource> validator, @Nullable IContentsListener listener, int x, int y, Slot.@Nullable Section section) {
        return at(ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), validator, listener, x, y, section);
    }

    public static BasicInventorySlot at(@Range(from = 1, to = Long.MAX_VALUE) long capacity, Predicate<ItemResource> validator, @Nullable IContentsListener listener,
          int x, int y, Slot.@Nullable Section section) {
        Objects.requireNonNull(validator, "Item validity check cannot be null");
        if (capacity < 1) {
            throw new IllegalArgumentException("Slots with a custom capacity must allow at least one item");
        }
        return new BasicInventorySlot(capacity, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(), validator, null, null, listener, x, y, section);
    }

    public static BasicInventorySlot at(BiPredicate<ItemResource, AutomationType> canExtract, BiPredicate<ItemResource, AutomationType> canInsert,
          @Nullable IContentsListener listener, int x, int y, Slot.@Nullable Section section) {
        return at(canExtract, canInsert, ConstantPredicates.alwaysTrue(), listener, x, y, section);
    }

    public static BasicInventorySlot at(BiPredicate<ItemResource, AutomationType> canExtract, BiPredicate<ItemResource, AutomationType> canInsert,
          Predicate<ItemResource> validator, @Nullable IContentsListener listener, int x, int y, Slot.@Nullable Section section) {
        Objects.requireNonNull(canExtract, "Extraction validity check cannot be null");
        Objects.requireNonNull(canInsert, "Insertion validity check cannot be null");
        Objects.requireNonNull(validator, "Item validity check cannot be null");
        return new BasicInventorySlot(canExtract, canInsert, validator, null, null, listener, x, y, section);
    }

    private final ItemAccess itemAccess = new InventorySlotItemAccess(this, AutomationType.INTERNAL);
    private final int x;
    private final int y;
    private final Slot.@Nullable Section section;
    protected boolean obeyStackLimit = true;
    private ContainerSlotType slotType = ContainerSlotType.NORMAL;
    @Nullable
    private SlotOverlay slotOverlay;
    private boolean isRecipeCraftingSlot;
    @Nullable
    private Consumer<ISupportsWarning<?>> warningAdder;

    protected BasicInventorySlot(BiPredicate<ItemResource, AutomationType> canExtract, BiPredicate<ItemResource, AutomationType> canInsert,
          Predicate<ItemResource> validator, @Nullable RateLimitTracker insertionRateLimiter, @Nullable RateLimitTracker extractionRateLimiter,
          @Nullable IContentsListener listener, int x, int y, Slot.@Nullable Section section) {
        this(Item.ABSOLUTE_MAX_STACK_SIZE, canExtract, canInsert, validator, insertionRateLimiter, extractionRateLimiter, listener, x, y, section);
    }

    protected BasicInventorySlot(@Range(from = 0, to = Long.MAX_VALUE) long capacity, BiPredicate<ItemResource, AutomationType> canExtract,
          BiPredicate<ItemResource, AutomationType> canInsert, Predicate<ItemResource> validator, @Nullable RateLimitTracker insertionRateLimiter,
          @Nullable RateLimitTracker extractionRateLimiter, @Nullable IContentsListener listener, int x, int y, Slot.@Nullable Section section) {
        this.x = x;
        this.y = y;
        this.section = section;
        super(capacity, canExtract, canInsert, validator, insertionRateLimiter, extractionRateLimiter, listener);
    }

    public int getGuiX() {
        return x;
    }

    public int getGuiY() {
        return y;
    }

    @Override
    @Range(from = 0, to = Long.MAX_VALUE)
    public long capacityAsLong(ItemResource resource) {
        //Note: The below logic gracefully handles when zero is returned from super due to the resource not being valid
        long capacity = super.capacityAsLong(resource);
        return obeyStackLimit && !resource.isEmpty() ? Math.min(capacity, resource.getMaxStackSize()) : capacity;
    }

    @Nullable
    @Override
    public InventoryContainerSlot createContainerSlot(Player player) {
        if (section == null) {
            return null;
        }
        return new InventoryContainerSlot(this, x, y, slotType, slotOverlay, warningAdder);
    }

    @Contract("_ -> this")
    public BasicInventorySlot setSlotType(ContainerSlotType slotType) {
        //TODO - 1.18: Re-evaluate this method as for the most part we now seem to be handling this in GuiMekanism
        // and figuring it out based on the data type; which at the very least means we can probably remove some
        // calls to this. Though there are also some cases where we want to override it where it doesn't now as
        // the fallback sets it to normal basically regardless (see evaporation multiblock and input slots)
        this.slotType = slotType;
        return this;
    }

    @Contract("_ -> this")
    public BasicInventorySlot tracksWarnings(@Nullable Consumer<ISupportsWarning<?>> warningAdder) {
        this.warningAdder = warningAdder;
        return this;
    }

    @Contract("_ -> this")
    public BasicInventorySlot setSlotOverlay(@Nullable SlotOverlay slotOverlay) {
        this.slotOverlay = slotOverlay;
        return this;
    }

    @Contract("_ -> this")
    public BasicInventorySlot setRecipeCraftingSlot(boolean isRecipeCraftingSlot) {
        this.isRecipeCraftingSlot = isRecipeCraftingSlot;
        return this;
    }

    public boolean isRecipeCraftingSlot() {
        return isRecipeCraftingSlot;
    }

    public final Slot.Section getSection() {
        return Objects.requireNonNull(section);
    }

    @Nullable
    protected final SlotOverlay getSlotOverlay() {
        return slotOverlay;
    }

    protected final ContainerSlotType getSlotType() {
        return slotType;
    }

    @Nullable
    protected final Consumer<ISupportsWarning<?>> getWarningAdder() {
        return warningAdder;
    }

    public ItemAccess asItemAccess() {
        return itemAccess;
    }
}