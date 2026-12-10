package mekanism.client.registries;

import mekanism.client.model.energycube.EnergyCubeBaseLoader;
import mekanism.common.Mekanism;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.MekanismDeferredRegister;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;

public class MekanismModelLoaders {

    private MekanismModelLoaders() {
    }

    public static final MekanismDeferredRegister<UnbakedModelLoader<?>> LOADERS = new MekanismDeferredRegister<>(NeoForgeClientRegistries.Keys.UNBAKED_MODEL_LOADER, Mekanism.MODID);

    public static final MekanismDeferredHolder<UnbakedModelLoader<?>, EnergyCubeBaseLoader> ENERGY_CUBE = LOADERS.register("energy_cube", EnergyCubeBaseLoader::new);
}