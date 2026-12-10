package mekanism.common.registries;

import java.util.function.UnaryOperator;
import mekanism.common.ChemicalConstants;
import mekanism.common.Mekanism;
import mekanism.common.fluid.MekanismFluid;
import mekanism.common.item.ItemNutritionalPasteBucket;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidRegistryObject;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.LiquidBlock;

public class MekanismFluids {

    private MekanismFluids() {
    }

    public static final FluidDeferredRegister FLUIDS = new FluidDeferredRegister(Mekanism.MODID);

    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> HYDROGEN = FLUIDS.registerLiquidChemical(ChemicalConstants.HYDROGEN);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> OXYGEN = FLUIDS.registerLiquidChemical(ChemicalConstants.OXYGEN);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> CHLORINE = FLUIDS.registerLiquidChemical(ChemicalConstants.CHLORINE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> SULFUR_DIOXIDE = FLUIDS.registerLiquidChemical(ChemicalConstants.SULFUR_DIOXIDE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> SULFUR_TRIOXIDE = FLUIDS.registerLiquidChemical(ChemicalConstants.SULFUR_TRIOXIDE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> SULFURIC_ACID = FLUIDS.registerLiquidChemical(ChemicalConstants.SULFURIC_ACID);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> HYDROGEN_CHLORIDE = FLUIDS.registerLiquidChemical(ChemicalConstants.HYDROGEN_CHLORIDE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> HYDROFLUORIC_ACID = FLUIDS.registerLiquidChemical(ChemicalConstants.HYDROFLUORIC_ACID);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> URANIUM_OXIDE = FLUIDS.registerLiquidChemical(ChemicalConstants.URANIUM_OXIDE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> URANIUM_HEXAFLUORIDE = FLUIDS.registerLiquidChemical(ChemicalConstants.URANIUM_HEXAFLUORIDE);
    //Internal gases
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> ETHENE = FLUIDS.registerLiquidChemical(ChemicalConstants.ETHENE);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> SODIUM = FLUIDS.registerLiquidChemical(ChemicalConstants.SODIUM);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> SUPERHEATED_SODIUM = FLUIDS.registerLiquidChemical(ChemicalConstants.SUPERHEATED_SODIUM);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> BRINE = FLUIDS.register("brine", 0xFFFEEF9C);
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> LITHIUM = FLUIDS.registerLiquidChemical(ChemicalConstants.LITHIUM);

    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> STEAM = FLUIDS.register("steam", CommonColors.WHITE).textured(Mekanism.rl("mek_liquid/steam"));
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> HEAVY_WATER = FLUIDS.register("heavy_water", 0xFF0D1455)
          .textured(Identifier.withDefaultNamespace("block/water_still"), Identifier.withDefaultNamespace("block/water_flow"));
    public static final FluidRegistryObject<MekanismFluid, LiquidBlock, ItemNutritionalPasteBucket> NUTRITIONAL_PASTE = FLUIDS.register("nutritional_paste",
          ItemNutritionalPasteBucket::new, UnaryOperator.identity(), 0xFFEB6CA3);
}