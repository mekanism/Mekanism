package mekanism.common.inventory.container;

import mekanism.api.gear.IModuleHelper;
import mekanism.api.security.IItemSecurityUtils;
import mekanism.common.inventory.container.slot.ArmorSlot;
import mekanism.common.inventory.container.slot.OffhandSlot;
import mekanism.common.inventory.container.slot.TransactionalSlot;
import mekanism.common.registries.MekanismContainerTypes;
import mekanism.common.util.ItemAccessUtils;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ModuleTweakerContainer extends MekanismContainer {

    public ModuleTweakerContainer(int id, Inventory inv) {
        super(MekanismContainerTypes.MODULE_TWEAKER, id, inv);
        addSlotsAndOpen();
    }

    @Override
    protected void addInventorySlots(Inventory inv) {
        int armorInventorySize = 4;
        for (int index = 0; index < armorInventorySize; index++) {
            EquipmentSlot slotType = EquipmentSlot.VALUES.get(2 + armorInventorySize - index - 1);
            addSlot(new ArmorSlot(inv, 36 + slotType.ordinal() - 2, 8, 8 + index * 18, slotType) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int slotY = 0; slotY < Inventory.getSelectionSize(); slotY++) {
            addSlot(new TransactionalSlot(inv, slotY, 58 + slotY * 18, 161, Slot.Section.HOTBAR) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addSlot(new OffhandSlot(inv, Inventory.SLOT_OFFHAND, 8, 16 + 18 * 4, inv.player) {
            @Override
            public boolean mayPickup(Player player) {
                return false;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    public static <ITEM extends TypedInstance<Item> & DataComponentGetter> boolean isTweakableItem(Player player, ITEM instance) {
        return IModuleHelper.INSTANCE.getModuleContainer(instance) != null && IItemSecurityUtils.INSTANCE.canAccess(player, ItemAccessUtils.sideEffectFreeAccess(instance, 1));
    }

    public static boolean hasTweakableItem(Player player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (isTweakableItem(player, inventory.getItem(slot))) {
                return true;
            }
        }
        for (EquipmentSlot equipmentslot : EquipmentSlotGroup.ARMOR) {
            if (equipmentslot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                ItemStack armorStack = player.getItemBySlot(equipmentslot);
                if (!armorStack.isEmpty() && isTweakableItem(player, armorStack)) {
                    return true;
                }
            }
        }
        return isTweakableItem(player, player.getOffhandItem());
    }

    @Override
    public boolean canPlayerAccess(Player player) {
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;//opened from hotkey
    }
}
