package mekanism.generators.common.registries;

import mekanism.common.fluid.MekanismFluid;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidRegistryObject;
import mekanism.generators.common.GeneratorsChemicalConstants;
import mekanism.generators.common.MekanismGenerators;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;

public class GeneratorsFluids {

    private GeneratorsFluids() {
    }

    public static final FluidDeferredRegister FLUIDS = new FluidDeferredRegister(MekanismGenerators.MODID);

    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> BIOETHANOL = FLUIDS.register("bioethanol",
          properties -> properties.lightEmission(Level.MAX_BRIGHTNESS), 0xFFCEEB3D);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> DEUTERIUM = FLUIDS.registerLiquidChemical(GeneratorsChemicalConstants.DEUTERIUM);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> FUSION_FUEL = FLUIDS.register("fusion_fuel", 0xFF7E007D);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> TRITIUM = FLUIDS.register("tritium", 0xFF64FF70);
}