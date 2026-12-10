package mekanism.common.registries;

import mekanism.common.Mekanism;
import mekanism.common.content.gear.ModuleDispenseBehavior;
import mekanism.common.item.block.ItemBlockFluidTank.FluidTankItemDispenseBehavior;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;

public class MekanismDispenseBehaviors {

    private MekanismDispenseBehaviors() {
    }

    public static final DeferredMapCodecRegister<DispenseBehavior> BEHAVIORS = new DeferredMapCodecRegister<>(Registries.DISPENSE_BEHAVIOR_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<DispenseBehavior, FluidTankItemDispenseBehavior> FLUID_TANK = BEHAVIORS.registerUnitCodec("fluid_tank", () -> FluidTankItemDispenseBehavior.INSTANCE);
    public static final DeferredMapCodecHolder<DispenseBehavior, ModuleDispenseBehavior> MODULE = BEHAVIORS.registerUnitCodec("module", () -> ModuleDispenseBehavior.INSTANCE);
}