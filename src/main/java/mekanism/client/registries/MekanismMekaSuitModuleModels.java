package mekanism.client.registries;

import mekanism.api.MekanismClientRegistries;
import mekanism.api.gear.MekaSuitModuleModel;
import mekanism.api.gear.ModuleData;
import mekanism.client.registration.MekanismDeferredDependentRegister;
import mekanism.common.Mekanism;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registries.MekanismModules;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public class MekanismMekaSuitModuleModels {

    private MekanismMekaSuitModuleModels() {
    }

    public static final MekanismDeferredDependentRegister<ModuleData<?>, MekaSuitModuleModel> MODELS = new MekanismDeferredDependentRegister<>(MekanismClientRegistries.Keys.MEKA_SUIT_MODULE_MODEL, Mekanism.MODID);
    private static final Identifier MODEL = Mekanism.rl("entity/mekasuit_modules");

    public static final MekanismDeferredHolder<MekaSuitModuleModel, MekaSuitModuleModel> JETPACK = MODELS.register(MekanismModules.JETPACK_UNIT,
          () -> new MekaSuitModuleModel(MODEL, "jetpack", EquipmentSlot.CHEST));
    public static final MekanismDeferredHolder<MekaSuitModuleModel, MekaSuitModuleModel> GRAVITATIONAL_MODULATOR = MODELS.register(MekanismModules.GRAVITATIONAL_MODULATING_UNIT,
          () -> new MekaSuitModuleModel(MODEL, "modulator", EquipmentSlot.CHEST));
    public static final MekanismDeferredHolder<MekaSuitModuleModel, MekaSuitModuleModel> ELYTRA = MODELS.register(MekanismModules.ELYTRA_UNIT,
          () -> new MekaSuitModuleModel(MODEL, "elytra", EquipmentSlot.CHEST, state -> state.isFallFlying));
}