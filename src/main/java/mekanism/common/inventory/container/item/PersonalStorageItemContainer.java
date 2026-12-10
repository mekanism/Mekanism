package mekanism.common.inventory.container.item;

import java.util.Objects;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.inventory.container.slot.TransactionalSlot;
import mekanism.common.lib.inventory.personalstorage.AbstractPersonalStorageItemInventory;
import mekanism.common.lib.inventory.personalstorage.ClientSidePersonalStorageInventory;
import mekanism.common.lib.inventory.personalstorage.PersonalStorageManager;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismContainerTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class PersonalStorageItemContainer extends MekanismItemContainer {

    private final AbstractPersonalStorageItemInventory itemInventory;

    public PersonalStorageItemContainer(int id, Inventory inv, InteractionHand hand, ItemAccess itemAccess, boolean isClientSide) {
        //We have to initialize this before actually adding the slots
        itemInventory = isClientSide ? new ClientSidePersonalStorageInventory()
                                     : Objects.requireNonNull(PersonalStorageManager.getInventoryFor(itemAccess, null), "Inventory not available");
        super(MekanismContainerTypes.PERSONAL_STORAGE_ITEM, id, inv, hand, itemAccess);
    }

    @Override
    protected boolean isValidType(ItemResource itemType) {
        if (super.isValidType(itemType)) {
            return itemType.is(MekanismBlocks.PERSONAL_BARREL) || itemType.is(MekanismBlocks.PERSONAL_CHEST);
        }
        return false;
    }

    @Override
    protected void addSlots(Player player) {
        super.addSlots(player);
        //Get all the inventory slots the item has
        for (IInventorySlot inventorySlot : itemInventory.getContainers()) {
            Slot containerSlot = inventorySlot.createContainerSlot(player);
            if (containerSlot != null) {
                addSlot(containerSlot);
            }
        }
    }

    public InteractionHand getHand() {
        return hand;
    }

    @Override
    protected int getInventoryYOffset() {
        return 140;
    }

    @Override
    protected TransactionalSlot createHotBarSlot(Inventory inv, int index, int x, int y) {
        // special handling to prevent removing the personal chest from the player's inventory slot
        if (index == inv.getSelectedSlot() && hand == InteractionHand.MAIN_HAND) {
            return new TransactionalSlot(inv, index, x, y, Slot.Section.HOTBAR) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }
            };
        }
        return super.createHotBarSlot(inv, index, x, y);
    }

    @Override
    public void clicked(int slotId, int dragType, ContainerInput containerInput, Player player) {
        if (containerInput == ContainerInput.SWAP) {
            if (hand == InteractionHand.OFF_HAND && dragType == Inventory.SLOT_OFFHAND) {
                //Block pressing f to swap it when it is in the offhand
                return;
            } else if (hand == InteractionHand.MAIN_HAND && Inventory.isHotbarSlot(dragType)) {
                //Block taking out of the selected slot (we don't validate we have a hotbar slot as we always should for this container)
                if (!hotBarSlots.get(dragType).mayPickup(player)) {
                    return;
                }
            }
        }
        super.clicked(slotId, dragType, containerInput, player);
    }
}