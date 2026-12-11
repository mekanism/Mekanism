package mekanism.common.loot;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.LootTable;

public abstract class BaseEntityLootTables extends EntityLootSubProvider {

    private final Set<Holder.Reference<EntityType<?>>> knownEntityTypes = new ReferenceOpenHashSet<>();

    protected BaseEntityLootTables(LootTableSubProvider.Context context) {
        super(FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override
    protected void add(EntityType<?> type, LootTable.Builder table) {
        //Overwrite the core register method to add to our list of known entity types
        //Note: This isn't the actual core method as that one takes a ResourceLocation, but all our things wil pass through this one
        super.add(type, table);
        knownEntityTypes.add(type.builtInRegistryHolder());
    }

    @Override
    protected Stream<Holder.Reference<EntityType<?>>> getKnownEntityTypes() {
        return knownEntityTypes.stream();
    }

    protected void add(Holder<EntityType<?>> typeProvider, LootTable.Builder table) {
        add(typeProvider.value(), table);
    }
}