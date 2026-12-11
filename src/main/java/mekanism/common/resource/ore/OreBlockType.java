package mekanism.common.resource.ore;

import java.util.List;
import mekanism.common.block.BlockOre;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;

public record OreBlockType(BlockRegistryObject<BlockOre, BlockItem> stone, BlockRegistryObject<BlockOre, BlockItem> deepslate) {

    public List<BlockReplacement> targetStates() {
        return OreFeatures.oreTargetList(stone.value(), deepslate.value());
    }
}