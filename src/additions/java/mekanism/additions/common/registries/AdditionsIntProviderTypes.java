package mekanism.additions.common.registries;

import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.world.ScaledIntProvider;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.IntProvider;

public class AdditionsIntProviderTypes {

    private AdditionsIntProviderTypes() {
    }

    public static final DeferredMapCodecRegister<IntProvider> INT_PROVIDER_TYPES = new DeferredMapCodecRegister<>(Registries.INT_PROVIDER_TYPE, MekanismAdditions.MODID);

    public static final DeferredMapCodecHolder<IntProvider, ScaledIntProvider> SCALED = INT_PROVIDER_TYPES.registerCodec("scaled", () -> ScaledIntProvider.CODEC);
}