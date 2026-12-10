package mekanism.generators.common.config;

import mekanism.common.config.BaseMekanismConfig;
import mekanism.common.config.value.CachedBooleanValue;
import mekanism.common.config.value.CachedDoubleValue;
import mekanism.common.config.value.CachedFloatValue;
import mekanism.common.config.value.CachedIntValue;
import mekanism.common.config.value.CachedLongValue;
import mekanism.common.lib.multiblock.CuboidStructureValidator;
import mekanism.common.util.EnumUtils;
import mekanism.generators.common.content.fission.FissionReactorMultiblockData;
import mekanism.generators.common.content.fusion.FusionReactorMultiblockData;
import mekanism.generators.common.content.turbine.TurbineValidator;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.fluids.FluidInstance;

public class GeneratorsConfig extends BaseMekanismConfig {

    public static final int DEFAULT_BLADES_PER_COIL = 4;
    public static final int DEFAULT_ENERGY_PER_TURBINE_COIL = Math.toIntExact(Math.round(Math.ceil(1000.0 / ((double) TurbineValidator.MAX_BLADES / DEFAULT_BLADES_PER_COIL))));//total max of 1000ish for max number of (default) coils.
    private static final int DEFAULT_FUSION_BURN_TEMP = 100_000_000;
    public static final double DEFAULT_FUSION_THERMOCOUPLE_EFFICIENCY = 0.02D;
    private final ModConfigSpec configSpec;

    public final CachedIntValue advancedSolarGeneration;

    public final CachedIntValue bioGeneration;
    public final CachedIntValue bioFuelPerItem;
    public final CachedLongValue bioTankCapacity;

    public final CachedIntValue heatGeneration;
    public final CachedIntValue heatGenerationLava;
    public final CachedIntValue heatGenerationNether;
    public final CachedLongValue heatTankCapacity;
    public final CachedIntValue heatGenerationFluidRate;

    public final CachedLongValue gbgTankCapacity;

    public final CachedIntValue solarGeneration;
    public final CachedIntValue turbineBladesPerCoil;
    public final CachedDoubleValue turbineVentChemicalFlow;
    public final CachedDoubleValue turbineDisperserChemicalFlow;
    public final CachedLongValue turbineEnergyCapacityPerVolume;
    public final CachedLongValue turbineChemicalPerTank;
    public final CachedIntValue condenserRate;
    public final CachedIntValue turbineEnergyPerCoil;

    public final CachedIntValue energyPerFusionFuel;
    public final CachedDoubleValue fusionFuelBurnTemp;
    public final CachedIntValue windGenerationMin;
    public final CachedIntValue windGenerationMax;
    public final CachedIntValue windGenerationMinY;
    public final CachedIntValue windGenerationMaxY;

    public final CachedIntValue energyPerFissionFuel;
    public final CachedDoubleValue fissionCasingHeatCapacity;
    public final CachedDoubleValue fissionSurfaceAreaTarget;
    public final CachedBooleanValue fissionMeltdownsEnabled;
    public final CachedFloatValue fissionMeltdownRadius;
    public final CachedDoubleValue fissionMeltdownChance;
    public final CachedDoubleValue fissionMeltdownRadiationMultiplier;
    public final CachedDoubleValue fissionPostMeltdownDamage;
    public final CachedDoubleValue defaultBurnRate;
    public final CachedIntValue burnPerAssembly;
    public final CachedLongValue maxFuelPerAssembly;
    public final CachedLongValue fissionCooledCoolantPerTank;
    public final CachedLongValue fissionHeatedCoolantPerTank;
    public final CachedDoubleValue fissionExcessWasteRatio;

    public final CachedLongValue hohlraumMaxGas;
    public final CachedIntValue hohlraumFillRate;

    public final CachedDoubleValue fusionThermocoupleEfficiency;
    public final CachedDoubleValue fusionCasingThermalConductivity;
    public final CachedDoubleValue fusionWaterHeatingRatio;
    public final CachedLongValue fusionFuelCapacity;
    public final CachedLongValue fusionEnergyCapacity;
    public final CachedLongValue fusionWaterPerInjection;
    public final CachedLongValue fusionSteamPerInjection;
    public final CachedIntValue fusionJoulesPerEnergy;
    public final CachedIntValue fusionMaxPassiveGen;

    GeneratorsConfig() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        GeneratorsConfigTranslations.SERVER_HOHLRAUM.applyToBuilder(builder).push("hohlraum");
        {
            hohlraumMaxGas = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_HOHLRAUM_CAPACITY.applyToBuilder(builder)
                  .defineInRange("capacity", 10, 1, Long.MAX_VALUE));
            hohlraumFillRate = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_HOHLRAUM_FILL_RATE.applyToBuilder(builder)
                  .defineInRange("fillRate", 1, 1, Integer.MAX_VALUE));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_GENERATOR_SOLAR.applyToBuilder(builder).push("solar_generator");
        {
            solarGeneration = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_SOLAR_GENERATION.applyToBuilder(builder)
                  .defineInRange("solarGeneration", 2, 0, Integer.MAX_VALUE));
            advancedSolarGeneration = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_SOLAR_GENERATION_ADVANCED.applyToBuilder(builder)
                  .defineInRange("advancedSolarGeneration", 12, 0, Integer.MAX_VALUE));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_GENERATOR_BIO.applyToBuilder(builder).push("bio_generator");
        {
            bioGeneration = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_BIO_GENERATION.applyToBuilder(builder)
                  .defineInRange("bioGeneration", 25, 0, Integer.MAX_VALUE));
            int perItem = 64;
            bioFuelPerItem = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_BIO_FUEL_PER_ITEM.applyToBuilder(builder).defineInRange(
                  "bioFuelPerItem", perItem, 1, Integer.MAX_VALUE));
            //Default the tank capacity to be able to fit a full biofuel block
            bioTankCapacity = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_BIO_TANK_CAPACITY.applyToBuilder(builder)
                  .defineInRange("tankCapacity", 9 * perItem, 1, Long.MAX_VALUE));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_GENERATOR_HEAT.applyToBuilder(builder).push("heat_generator");
        {
            heatGeneration = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_HEAT_GENERATION.applyToBuilder(builder)
                  .defineInRange("heatGeneration", 100, 0, Integer.MAX_VALUE));
            heatGenerationLava = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_HEAT_GEN_LAVA.applyToBuilder(builder)
                  .defineInRange("heatGenerationLava", 7, 0, Integer.MAX_VALUE / (EnumUtils.DIRECTIONS.length + 1)));
            heatGenerationNether = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_HEAT_GEN_NETHER.applyToBuilder(builder)
                  .defineInRange("heatGenerationNether", 10, 0, Integer.MAX_VALUE));
            heatTankCapacity = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_HEAT_TANK_CAPACITY.applyToBuilder(builder)
                  .defineInRange("tankCapacity", FluidInstance.BUCKET_VOLUME, 1, Long.MAX_VALUE));
            heatGenerationFluidRate = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_HEAT_FLUID_RATE.applyToBuilder(builder)
                  .define("heatGenerationFluidRate", 100, value -> value instanceof Integer i && i > 0 && i <= heatTankCapacity.getOrDefault()));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_GENERATOR_GAS.applyToBuilder(builder).push("gas_generator");
        {
            gbgTankCapacity = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_GAS_TANK_CAPACITY.applyToBuilder(builder)
                  .defineInRange("tankCapacity", FluidInstance.BUCKET_VOLUME, 1, Long.MAX_VALUE));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_GENERATOR_WIND.applyToBuilder(builder).push("wind_generator");
        {
            windGenerationMin = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_WIND_GEN_MIN.applyToBuilder(builder)
                  .defineInRange("generationMin", 1, 0, Integer.MAX_VALUE));
            //TODO: Should this be capped by the min generator?
            windGenerationMax = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_WIND_GEN_MAX.applyToBuilder(builder)
                  .defineInRange("generationMax", 5, 0, Integer.MAX_VALUE));
            windGenerationMinY = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_WIND_GEN_MIN_Y.applyToBuilder(builder)
                  .defineInRange("minY", 24, DimensionType.MIN_Y, DimensionType.MAX_Y - 1));
            //Note: We just require that the maxY is greater than the minY, nothing goes badly if it is set above the max y of the world though
            // as it is just used for range clamping
            windGenerationMaxY = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_GENERATOR_WIND_GEN_MAX_Y.applyToBuilder(builder)
                  .define("maxY", DimensionType.MAX_Y, value -> value instanceof Integer && (Integer) value > windGenerationMinY.getOrDefault()));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_TURBINE.applyToBuilder(builder).push("turbine");
        {
            turbineBladesPerCoil = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_TURBINE_BLADES.applyToBuilder(builder)
                  .defineInRange("bladesPerCoil", DEFAULT_BLADES_PER_COIL, 1, 12));
            turbineVentChemicalFlow = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_TURBINE_RATE_VENT.applyToBuilder(builder)
                  .defineInRange("ventChemicalFlow", 32D * FluidInstance.BUCKET_VOLUME, 0.1, 1_024 * FluidInstance.BUCKET_VOLUME));
            turbineDisperserChemicalFlow = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_TURBINE_RATE_DISPERSER.applyToBuilder(builder)
                  .defineInRange("disperserChemicalFlow", 1_280D, 0.1, 1_024 * FluidInstance.BUCKET_VOLUME));
            condenserRate = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_TURBINE_RATE_CONDENSER.applyToBuilder(builder)
                  .defineInRange("condenserRate", 64 * FluidInstance.BUCKET_VOLUME, 1, 2_000 * FluidInstance.BUCKET_VOLUME));
            turbineEnergyCapacityPerVolume = CachedLongValue.define(this, builder, GeneratorsConfigTranslations.SERVER_TURBINE_ENERGY_CAPACITY,
                  "energyCapacityPerVolume", 100, 1L, 1_000_000_000_000L);
            //Note: We use maxVolume as it still is a large number, and we have no reason to go higher even if some things we technically could
            int maxTurbine = TurbineValidator.MAX_BASE * TurbineValidator.MAX_BASE * CuboidStructureValidator.MAX_SIZE;
            turbineChemicalPerTank = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_TURBINE_CHEMICAL_CAPACITY.applyToBuilder(builder)
                  .defineInRange("chemicalPerTank", 64L * FluidInstance.BUCKET_VOLUME, 1, Long.MAX_VALUE / maxTurbine));
            turbineEnergyPerCoil = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_TURBINE_ENERGY_PER_COIL.applyToBuilder(builder)
                  .defineInRange("energyPerCoil", DEFAULT_ENERGY_PER_TURBINE_COIL, 0, Integer.MAX_VALUE));
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_FISSION.applyToBuilder(builder).push("fission_reactor");
        {
            energyPerFissionFuel = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_FUEL_ENERGY.applyToBuilder(builder)
                  .defineInRange("energyPerFissionFuel", 1_000_000, 0, Integer.MAX_VALUE));
            fissionCasingHeatCapacity = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION__CASING_HEAT_CAPACITY.applyToBuilder(builder)
                  .defineInRange("casingHeatCapacity", 1_000D, 1, 1_000_000));
            fissionSurfaceAreaTarget = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_SURFACE_AREA.applyToBuilder(builder)
                  .defineInRange("surfaceAreaTarget", 4D, 1D, Double.MAX_VALUE));
            defaultBurnRate = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_DEFAULT_BURN_RATE.applyToBuilder(builder)
                  .defineInRange("defaultBurnRate", 0.1D, 0.001D, 1D));
            burnPerAssembly = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_BURN_PER_ASSEMBLY.applyToBuilder(builder)
                  .defineInRange("burnPerAssembly", 1, 1, 1_000_000));
            maxFuelPerAssembly = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_FUEL_CAPACITY.applyToBuilder(builder)
                  .defineInRange("maxFuelPerAssembly", 8L * FluidInstance.BUCKET_VOLUME, 1, Long.MAX_VALUE / 4_096));
            int maxVolume = CuboidStructureValidator.MAX_SIZE * CuboidStructureValidator.MAX_SIZE * CuboidStructureValidator.MAX_SIZE;
            fissionCooledCoolantPerTank = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_COOLED_COOLANT_CAPACITY.applyToBuilder(builder)
                  .defineInRange("cooledCoolantPerTank", 100L * FluidInstance.BUCKET_VOLUME, 1, Integer.MAX_VALUE / maxVolume));
            fissionHeatedCoolantPerTank = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_HEATED_COOLANT_CAPACITY.applyToBuilder(builder)
                  .defineInRange("heatedCoolantPerTank", 1_000L * FluidInstance.BUCKET_VOLUME, 1_000, Long.MAX_VALUE / maxVolume));
            fissionExcessWasteRatio = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_EXCESS_WASTE.applyToBuilder(builder)
                  .defineInRange("excessWaste", 0.9D, 0.001D, 1D));

            GeneratorsConfigTranslations.SERVER_FISSION_MELTDOWNS.applyToBuilder(builder).push("meltdowns");
            {
                fissionMeltdownsEnabled = CachedBooleanValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_MELTDOWNS_ENABLED.applyToBuilder(builder)
                      .define("enabled", true));
                fissionMeltdownRadius = CachedFloatValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_MELTDOWNS_RADIUS.applyToBuilder(builder)
                      .defineInRange("radius", 8D, 1, 500));
                fissionMeltdownChance = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_MELTDOWNS_CHANCE.applyToBuilder(builder)
                      .defineInRange("chance", 0.001D, 0D, 1D));
                fissionMeltdownRadiationMultiplier = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_MELTDOWNS_RADIATION_MULTIPLIER.applyToBuilder(builder)
                      .defineInRange("radiationMultiplier", 50, 0.1, 1_000_000));
                fissionPostMeltdownDamage = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FISSION_POST_MELTDOWN_DAMAGE.applyToBuilder(builder)
                      .defineInRange("postMeltdownDamage", 0.75 * FissionReactorMultiblockData.MAX_DAMAGE, 0, FissionReactorMultiblockData.MAX_DAMAGE));
            }
            builder.pop();
        }
        builder.pop();

        GeneratorsConfigTranslations.SERVER_FUSION.applyToBuilder(builder).push("fusion_reactor");
        {
            energyPerFusionFuel = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_FUEL_ENERGY.applyToBuilder(builder)
                  .defineInRange("fuelEnergy", DEFAULT_FUSION_BURN_TEMP / 10, 0, Integer.MAX_VALUE));
            fusionFuelBurnTemp = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_FUEL_BURN_TEMP.applyToBuilder(builder)
                  .defineInRange("fuelBurnTemp", (double) DEFAULT_FUSION_BURN_TEMP, 1, Integer.MAX_VALUE));
            fusionThermocoupleEfficiency = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_THERMOCOUPLE_EFFICIENCY.applyToBuilder(builder)
                  .defineInRange("thermocoupleEfficiency", DEFAULT_FUSION_THERMOCOUPLE_EFFICIENCY, 0D, 1D));
            fusionCasingThermalConductivity = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_THERMAL_CONDUCTIVITY.applyToBuilder(builder)
                  .defineInRange("casingThermalConductivity", 0.1D, 0.001D, 1D));
            fusionWaterHeatingRatio = CachedDoubleValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_HEATING_RATE.applyToBuilder(builder)
                  .defineInRange("waterHeatingRatio", 0.3D, 0D, 1D));
            fusionFuelCapacity = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_FUEL_CAPACITY.applyToBuilder(builder)
                  .defineInRange("fuelCapacity", FluidInstance.BUCKET_VOLUME, 2, 1_000L * FluidInstance.BUCKET_VOLUME));
            fusionEnergyCapacity = CachedLongValue.define(this, builder, GeneratorsConfigTranslations.SERVER_FUSION_ENERGY_CAPACITY,
                  "energyCapacity", 1_000_000_000, 1, Long.MAX_VALUE);
            long baseMaxWater = 1_000L * FluidInstance.BUCKET_VOLUME;
            fusionWaterPerInjection = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_WATER_INJECTION.applyToBuilder(builder)
                  .defineInRange("waterPerInjection", baseMaxWater, 1, Long.MAX_VALUE / FusionReactorMultiblockData.MAX_INJECTION));
            fusionSteamPerInjection = CachedLongValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_STEAM_INJECTION.applyToBuilder(builder)
                  .defineInRange("steamPerInjection", 100L * baseMaxWater, 1, Long.MAX_VALUE / FusionReactorMultiblockData.MAX_INJECTION));
            fusionJoulesPerEnergy = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_JOULES_PER_ENERGY.applyToBuilder(builder)
                  .defineInRange("joulesPerEnergy", 20, 1, Integer.MAX_VALUE));
            fusionMaxPassiveGen = CachedIntValue.wrap(this, GeneratorsConfigTranslations.SERVER_FUSION_MAX_PASSIVE_GEN.applyToBuilder(builder)
                  .defineInRange("maxPassiveGen", 1000, 1, Integer.MAX_VALUE));
        }
        builder.pop();

        configSpec = builder.build();
    }

    @Override
    public String getFileName() {
        return "generators";
    }

    @Override
    public String getTranslation() {
        return "General Config";
    }

    @Override
    public ModConfigSpec getConfigSpec() {
        return configSpec;
    }

    @Override
    public Type getConfigType() {
        return Type.SYNCED;
    }
}
