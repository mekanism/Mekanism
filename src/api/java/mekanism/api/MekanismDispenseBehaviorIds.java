package mekanism.api;

import java.util.List;
import mekanism.api.text.EnumColorCollection;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/// @since 10.8.0
public class MekanismDispenseBehaviorIds {

    private MekanismDispenseBehaviorIds() {
    }

    private static ResourceKey<List<DispenseBehavior>> key(String id) {
        return key(MekanismAPI.MEKANISM_MODID, id);
    }

    private static ResourceKey<List<DispenseBehavior>> key(String modid, String id) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(modid, id));
    }

    public static final ResourceKey<List<DispenseBehavior>> FLUID_TANK = key("fluid_tank");
    public static final ResourceKey<List<DispenseBehavior>> MODULES = key("modules");
    public static final ResourceKey<List<DispenseBehavior>> MEKASUIT = key("mekasuit");

    /// @apiNote Each key in this collection will only be present if Mekanism Additions is present, or a datapack adds it.
    public static final EnumColorCollection<ResourceKey<List<DispenseBehavior>>> BALLOON = EnumColorCollection.NAMES.map(name -> key(MekanismAPI.ADDITIONS_MODID, name + "_balloon"));
    /// @apiNote Only will be present if Mekanism Additions is present, or a datapack adds it.
    public static final ResourceKey<List<DispenseBehavior>> OBSIDIAN_TNT = key(MekanismAPI.ADDITIONS_MODID, "obsidian_tnt");
}