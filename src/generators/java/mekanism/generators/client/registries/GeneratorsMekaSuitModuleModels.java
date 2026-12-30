package mekanism.generators.client.registries;

import mekanism.api.MekanismClientRegistries;
import mekanism.api.gear.MekaSuitModuleModel;
import mekanism.api.gear.ModuleData;
import mekanism.client.registration.MekanismDeferredDependentRegister;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.registries.GeneratorsModules;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public class GeneratorsMekaSuitModuleModels {

    private GeneratorsMekaSuitModuleModels() {
    }

    public static final MekanismDeferredDependentRegister<ModuleData<?>, MekaSuitModuleModel> MODELS = new MekanismDeferredDependentRegister<>(MekanismClientRegistries.Keys.MEKA_SUIT_MODULE_MODEL, MekanismGenerators.MODID);
    private static final Identifier MODEL = MekanismGenerators.rl("entity/mekasuit_modules");

    public static final MekanismDeferredHolder<MekaSuitModuleModel, MekaSuitModuleModel> SOLAR_HELMET = MODELS.register(GeneratorsModules.SOLAR_RECHARGING_UNIT,
          () -> new MekaSuitModuleModel(MODEL, "solar_helmet", EquipmentSlot.HEAD));
}