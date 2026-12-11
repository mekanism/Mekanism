package mekanism.generators.common;

import java.util.ArrayList;
import java.util.List;
import mekanism.common.MekanismDataGenerator;
import mekanism.common.PersistingDisabledProvidersProvider;
import mekanism.generators.client.GeneratorsLangProvider;
import mekanism.generators.client.GeneratorsModelProvider;
import mekanism.generators.client.GeneratorsSoundProvider;
import mekanism.generators.client.GeneratorsSplashProvider;
import mekanism.generators.client.integration.emi.GeneratorsEmiDefaults;
import mekanism.generators.client.recipe_viewer.alias.GeneratorsAliasMapping;
import mekanism.generators.common.loot.GeneratorsBlockLootTables;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.server.packs.OverlayMetadataSection.OverlayEntry;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.conditions.WithConditions;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = MekanismGenerators.MODID)
public class GeneratorsDataGenerator {

    private GeneratorsDataGenerator() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        List<WithConditions<OverlayEntry>> overlays = new ArrayList<>();
        //Add Athena resource pack overlays
        MekanismDataGenerator.registerAthenaOverride(event, overlays);
        //Client side data generators
        event.addProvider(output -> MekanismDataGenerator.forModPack(output, GeneratorsLang.PACK_DESCRIPTION, overlays));
        event.addProvider(GeneratorsLangProvider::new);
        event.addProvider(GeneratorsSoundProvider::new);
        event.addProvider(output -> new GeneratorsModelProvider(output, event.getResourceManager(PackType.CLIENT_RESOURCES)));
        event.addProvider(GeneratorsSplashProvider::new);
        //Server side data generators
        event.addProvider(GeneratorsTagProvider::new);
        event.addProvider(GeneratorsDataMapsProvider::new);
        event.addProvider(GeneratorsEmiDefaults::new);
        //Data generator to help with persisting data when porting across MC versions when optional deps aren't updated yet
        // DO NOT ADD OTHERS AFTER THIS ONE
        PersistingDisabledProvidersProvider.addDisabledEmiProvider(event, GeneratorsAliasMapping::new);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onGatherRegistries(GatherDataRegistryEntriesEvent event) {
        MekanismDataGenerator.bootstrapConfigs(MekanismGenerators.MODID);
        event.lootTable(new SubProviderEntry(GeneratorsBlockLootTables::new, LootContextParamSets.BLOCK))
              .advancement(GeneratorsAdvancementProvider::new)
              .recipe(GeneratorsRecipeProvider::new)
        ;
    }
}