package mekanism.common.registries;

import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import mekanism.common.world.ConfigurableConstantInt;
import mekanism.common.world.ConfigurableUniformInt;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.IntProvider;

public class MekanismIntProviderTypes {

    private MekanismIntProviderTypes() {
    }

    public static final DeferredMapCodecRegister<IntProvider> INT_PROVIDER_TYPES = new DeferredMapCodecRegister<>(Registries.INT_PROVIDER_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<IntProvider, ConfigurableConstantInt> CONFIGURABLE_CONSTANT = INT_PROVIDER_TYPES.registerCodec("configurable_constant", () -> ConfigurableConstantInt.CODEC);
    public static final DeferredMapCodecHolder<IntProvider, ConfigurableUniformInt> CONFIGURABLE_UNIFORM = INT_PROVIDER_TYPES.registerUnitCodec("configurable_uniform", () -> ConfigurableUniformInt.SALT);
}