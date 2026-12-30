package mekanism.api.gear;

import java.util.function.Predicate;
import mekanism.api.functions.ConstantPredicates;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

/// Adds a model spec for a specific MekaSuit Module to allow it to render as part of the MekaSuit when installed and enabled.
///
/// @param location Asset location assumed to be for a model file that loads an obj file. The [Identifier] for the modules Mekanism adds is
/// `mekanism:entity/mekasuit_modules`
/// @param name     Unique name that will be checked for in all the module model files. For third party mods it is recommended this contains your modid.
/// @param slotType Equipment position the spec will be used for.
/// @param isActive Predicate to check if an entity should use the active or inactive model.
///
/// @since 10.8.1
public record MekaSuitModuleModel(Identifier location, String name, EquipmentSlot slotType, Predicate<HumanoidRenderState> isActive) {

    /// Adds a model spec for a specific MekaSuit Module to allow it to render as part of the MekaSuit when installed and enabled. This method causes the "active" model
    /// to always be selected.
    ///
    /// @param location Asset location assumed to be for a model file that loads an obj file. The [Identifier] for the modules Mekanism adds is
    /// `mekanism:entity/mekasuit_modules`
    /// @param name     Unique name that will be checked for in all the module model files. For third party mods it is recommended this contains your modid.
    /// @param slotType Equipment position the spec will be used for.
    public MekaSuitModuleModel(Identifier location, String name, EquipmentSlot slotType) {
        this(location, name, slotType, ConstantPredicates.alwaysTrue());
    }
}