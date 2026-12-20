package mekanism.common.registries;

import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import mekanism.common.world.ResizableDiskFeature;
import mekanism.common.world.ResizableOreFeature;
import mekanism.common.world.RetrogenOreFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;

public class MekanismFeatureTypes {

    private MekanismFeatureTypes() {
    }

    public static final DeferredMapCodecRegister<Feature> FEATURE_TYPES = new DeferredMapCodecRegister<>(Registries.FEATURE_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<Feature, ResizableDiskFeature> DISK = FEATURE_TYPES.registerCodec("disk", () -> ResizableDiskFeature.CODEC);
    public static final DeferredMapCodecHolder<Feature, ResizableOreFeature> ORE = FEATURE_TYPES.registerCodec("ore", () -> ResizableOreFeature.CODEC);
    public static final DeferredMapCodecHolder<Feature, RetrogenOreFeature> SIMPLE_RETROGEN_ORE = FEATURE_TYPES.registerCodec("retrogen_ore", () -> RetrogenOreFeature.CODEC);
}