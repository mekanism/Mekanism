package mekanism.client.model;

import mekanism.api.MekanismRegistries;
import mekanism.api.gear.MekaSuitModuleModel;
import mekanism.api.gear.ModuleData;
import mekanism.client.render.armor.MekaSuitArmor;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.client.registries.ClientRegistryCallback;

public class MekaSuitModuleModelCallback extends ClientRegistryCallback<ModuleData<?>, MekaSuitModuleModel> {

    public static final MekaSuitModuleModelCallback INSTANCE = new MekaSuitModuleModelCallback();

    private MekaSuitModuleModelCallback() {
        super(MekanismRegistries.MODULES, (_, _) -> {
        });
    }

    @Override
    public void onAdd(Registry<MekaSuitModuleModel> registry, int intId, ResourceKey<MekaSuitModuleModel> key, MekaSuitModuleModel model) {
        super.onAdd(registry, intId, key, model);
        MekanismModelCache.INSTANCE.registerMekaSuitModuleModel(model);
        MekaSuitArmor.registerModule(key, model);
    }
}