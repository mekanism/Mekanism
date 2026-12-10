package mekanism.additions.common.registries;

import java.util.List;
import mekanism.additions.common.block.BlockObsidianTNT.SpawnObsidianTNTDispenseBehavior;
import mekanism.additions.common.entity.baby.BabyType;
import mekanism.additions.common.item.ItemBalloon.BalloonDispenserBehavior;
import mekanism.additions.common.world.modifier.BabyEntitySpawnBiomeModifier;
import mekanism.additions.common.world.modifier.BabyEntitySpawnStructureModifier;
import mekanism.api.MekanismDispenseBehaviorIds;
import mekanism.api.text.EnumColorCollection;
import mekanism.common.util.DatapackRegistryUtils;
import net.minecraft.core.dispenser.EquipSulfurCubeDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class AdditionsDatapackRegistries {

    private AdditionsDatapackRegistries() {
    }

    public static void register(GatherDataRegistryEntriesEvent event) {
        event.add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
                  for (BabyType babyType : BabyType.VALUES) {
                      context.register(DatapackRegistryUtils.biomeModifier(babyType.id()), new BabyEntitySpawnBiomeModifier(babyType));
                  }
              })
              .add(NeoForgeRegistries.Keys.STRUCTURE_MODIFIERS, context -> {
                  for (BabyType babyType : BabyType.VALUES) {
                      context.register(DatapackRegistryUtils.structureModifier(babyType.id()), new BabyEntitySpawnStructureModifier(babyType));
                  }
              })
              .add(Registries.DISPENSE_BEHAVIOR, context -> {
                  context.register(MekanismDispenseBehaviorIds.OBSIDIAN_TNT, List.of(EquipSulfurCubeDispenseBehavior.INSTANCE, SpawnObsidianTNTDispenseBehavior.INSTANCE));
                  EnumColorCollection.zipApply(MekanismDispenseBehaviorIds.BALLOON, EnumColorCollection.VALUES, (key, color) ->
                        context.register(key, List.of(new BalloonDispenserBehavior(color))));
              })
        ;
    }
}