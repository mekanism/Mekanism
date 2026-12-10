package mekanism.common.item.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.lib.inventory.personalstorage.AbstractPersonalStorageItemInventory;
import mekanism.common.lib.inventory.personalstorage.ClientSidePersonalStorageInventory;
import mekanism.common.lib.inventory.personalstorage.PersonalStorageManager;
import mekanism.common.lib.transaction.TransactionHelper;
import mekanism.common.tile.TileEntityPersonalStorage;
import net.minecraft.core.Holder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/// Loot function which copies the Personal Storage inventory to the saved data and adds an inv id to the stack
public class PersonalStorageContentsLootFunction extends LootItemConditionalFunction.ContextUser {

    public static final MapCodec<PersonalStorageContentsLootFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i)
          .apply(i, PersonalStorageContentsLootFunction::new)
    );

    private PersonalStorageContentsLootFunction(Optional<Holder<LootItemCondition>> condition) {
        super(condition);
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(PersonalStorageContentsLootFunction::new);
    }

    @Override
    public MapCodec<PersonalStorageContentsLootFunction> codec() {
        return MekanismLootFunctions.PERSONAL_STORAGE.value();
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext lootContext) {
        BlockEntity blockEntity = lootContext.getOptional(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof TileEntityPersonalStorage personalStorage) {
            List<IInventorySlot> tileSlots = personalStorage.getInventorySlots();
            //Validate that at least one slot has something stored
            if (!ContainerType.ITEM.areContainersEmpty(tileSlots)) {
                try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
                    AbstractPersonalStorageItemInventory destInv;
                    if (EffectiveSide.get().isClient()) {
                        destInv = new ClientSidePersonalStorageInventory();
                    } else {
                        destInv = Objects.requireNonNull(PersonalStorageManager.getInventoryFor(ItemAccess.forStack(stack), transaction), "Inventory not available?!");
                    }
                    List<IInventorySlot> containers = destInv.getContainers();
                    //Best effort at copying if for some unknown reason the list sizes don't match
                    int size = Math.min(tileSlots.size(), containers.size());
                    for (int i = 0; i < size; i++) {
                        IInventorySlot tileSlot = tileSlots.get(i);
                        if (!tileSlot.isEmpty()) {
                            containers.get(i).copyContents(tileSlot, transaction);
                        }
                    }
                    transaction.commit();
                }
            }
        }
        return stack;
    }

    @Override
    public Set<ContextKey<?>> getRequiredParams() {
        return MekanismLootFunctions.BLOCK_ENTITY_LOOT_CONTEXT;
    }
}