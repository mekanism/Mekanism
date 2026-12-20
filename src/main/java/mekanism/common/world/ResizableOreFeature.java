package mekanism.common.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.IntSupplier;
import mekanism.api.SerializationConstants;
import mekanism.api.functions.FloatSupplier;
import mekanism.common.config.MekanismConfig;
import mekanism.common.config.WorldConfig.OreVeinConfig;
import mekanism.common.config.value.CachedFloatValue;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.registries.MekanismFeatureTypes;
import mekanism.common.resource.ore.OreType.OreVeinType;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;

//Modified copy of vanilla's OreFeature but to support ResizableOreFeatureConfig
public class ResizableOreFeature extends RetrogenOreFeature {

    public static final MapCodec<ResizableOreFeature> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
          Codec.list(BlockReplacement.CODEC).fieldOf(SerializationConstants.TARGETS).forGetter(feature -> feature.targetStates),
          OreVeinType.CODEC.fieldOf(SerializationConstants.ORE_TYPE).forGetter(feature -> feature.oreVeinType),
          Codec.BOOL.optionalFieldOf(SerializationConstants.RETRO_GEN, false).forGetter(feature -> feature.retrogen)
    ).apply(builder, (targetStates, oreVeinType, retrogen) -> {
        OreVeinConfig veinConfig = MekanismConfig.world.getVeinConfig(oreVeinType);
        return new ResizableOreFeature(targetStates, oreVeinType, veinConfig.maxVeinSize(), veinConfig.discardChanceOnAirExposure(), retrogen);
    }));

    private final OreVeinType oreVeinType;
    private final IntSupplier size;
    private final FloatSupplier discardChanceOnAirExposure;

    public ResizableOreFeature(List<BlockReplacement> targetStates, OreVeinType oreVeinType, CachedIntValue size, CachedFloatValue discardChanceOnAirExposure, boolean retrogen) {
        super(targetStates, size.getOrDefault(), discardChanceOnAirExposure.getOrDefault(), retrogen);
        this.oreVeinType = oreVeinType;
        this.size = size;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }

    @Override
    public MapCodec<ResizableOreFeature> codec() {
        return MekanismFeatureTypes.ORE.get();
    }

    @Override
    public final int size() {
        return this.size.getAsInt();
    }

    @Override
    public final float discardChanceOnAirExposure() {
        return this.discardChanceOnAirExposure.getAsFloat();
    }
}