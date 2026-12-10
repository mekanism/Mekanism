package mekanism.generators.common.content.fusion;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mekanism.api.AutomationType;
import mekanism.api.SerializationConstants;
import mekanism.api.chemical.ChemicalIds;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.fluid.IFluidTank;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.heat.HeatAPI;
import mekanism.api.heat.HeatAPI.HeatTransfer;
import mekanism.api.heat.IHeatCapacitor;
import mekanism.api.math.MathUtils;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.energy.VariableCapacityEnergyContainer;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import mekanism.common.capabilities.heat.BasicHeatCapacitor;
import mekanism.common.capabilities.heat.ITileHeatHandler;
import mekanism.common.capabilities.heat.VariableHeatCapacitor;
import mekanism.common.capabilities.proxy.AutomatedResourceHandler;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.integration.computer.ComputerException;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerChemicalTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerFluidTankWrapper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.SyntheticComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.BasicInventorySlot;
import mekanism.common.lib.multiblock.IValveHandler.ValveData;
import mekanism.common.lib.multiblock.MultiblockData;
import mekanism.common.tile.prefab.TileEntityStructuralMultiblock;
import mekanism.common.util.ChemicalUtils;
import mekanism.common.util.EnergyUtils;
import mekanism.common.util.HeatUtils;
import mekanism.common.util.ItemAccessUtils;
import mekanism.common.util.ResourceUtils;
import mekanism.common.util.WorldUtils;
import mekanism.generators.common.GeneratorTags;
import mekanism.generators.common.config.GeneratorsConfig;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import mekanism.generators.common.registries.GeneratorsDamageTypes;
import mekanism.generators.common.registries.GeneratorsDataComponents;
import mekanism.generators.common.tile.fusion.TileEntityFusionReactorBlock;
import mekanism.generators.common.tile.fusion.TileEntityFusionReactorPort;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public class FusionReactorMultiblockData extends MultiblockData {

    public static final String HEAT_TAB = "heat";
    public static final String FUEL_TAB = "fuel";
    public static final String STATS_TAB = "stats";

    public static final int DEFAULT_INJECTION_RATE = 2;
    public static final int MAX_INJECTION = 98;//this is the effective cap in the GUI, as text field is limited to 2 chars
    public static final boolean DEFAULT_BURNING = false;
    //Reaction characteristics
    private static final double BURN_RATIO = 1;
    //Thermal characteristics
    private static final long PLASMA_HEAT_CAPACITY = 100;
    private static final double CASE_HEAT_CAPACITY = 1;
    private static final double INVERSE_INSULATION = 100_000;
    //Heat transfer metrics
    private static final double PLASMA_CASE_CONDUCTIVITY = 0.2;
    //with default configs, how much heat is handled by the thermocouple at 98 (air cooled). Measured in-game
    private static final double DEFAULT_AIR_COOL_MAX_THERMOCOUPLE_AT_98 = 980_000_001 * GeneratorsConfig.DEFAULT_FUSION_THERMOCOUPLE_EFFICIENCY;

    private final List<CapabilityOutputTarget<EnergyHandler>> energyOutputTargets = new ArrayList<>();
    private final List<CapabilityOutputTarget<ResourceHandler<ChemicalResource>>> chemicalOutputTargets = new ArrayList<>();
    private final Set<ITileHeatHandler> heatHandlers = new ObjectOpenHashSet<>();

    @ContainerSync
    private boolean burning = DEFAULT_BURNING;

    @ContainerSync
    private final IEnergyContainer energyContainer;
    @ContainerSync
    private int lastPassiveGen;

    final BasicHeatCapacitor heatCapacitor;

    @ContainerSync(tags = HEAT_TAB)
    @WrappingComputerMethod(wrapper = ComputerFluidTankWrapper.class, methodNames = {"getWater", "getWaterCapacity", "getWaterNeeded",
                                                                                     "getWaterFilledPercentage"}, docPlaceholder = "water tank")
    public IFluidTank waterTank;
    @ContainerSync(tags = HEAT_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getSteam", "getSteamCapacity", "getSteamNeeded",
                                                                                        "getSteamFilledPercentage"}, docPlaceholder = "steam tank")
    public IChemicalTank steamTank;

    private double biomeAmbientTemp;
    @ContainerSync(tags = HEAT_TAB)
    private double lastPlasmaTemperature;
    @ContainerSync
    private double lastCaseTemperature;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getEnvironmentalLoss")
    public double lastEnvironmentLoss;
    @ContainerSync
    @SyntheticComputerMethod(getter = "getTransferLoss")
    public double lastTransferLoss;

    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getDeuterium", "getDeuteriumCapacity", "getDeuteriumNeeded",
                                                                                        "getDeuteriumFilledPercentage"}, docPlaceholder = "deuterium tank")
    public IChemicalTank deuteriumTank;
    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getTritium", "getTritiumCapacity", "getTritiumNeeded",
                                                                                        "getTritiumFilledPercentage"}, docPlaceholder = "tritium tank")
    public IChemicalTank tritiumTank;
    @ContainerSync(tags = FUEL_TAB)
    @WrappingComputerMethod(wrapper = ComputerChemicalTankWrapper.class, methodNames = {"getDTFuel", "getDTFuelCapacity", "getDTFuelNeeded",
                                                                                        "getDTFuelFilledPercentage"}, docPlaceholder = "fuel tank")
    public IChemicalTank fuelTank;
    @ContainerSync(tags = {FUEL_TAB, HEAT_TAB, STATS_TAB}, getter = "getInjectionRate", setter = "setInjectionRate")
    private int injectionRate = DEFAULT_INJECTION_RATE;
    @ContainerSync(tags = {FUEL_TAB, HEAT_TAB, STATS_TAB})
    private int lastBurned;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getHohlraum", docPlaceholder = "Hohlraum slot")
    final BasicInventorySlot reactorSlot;

    private final PlasmaJournal plasmaJournal = new PlasmaJournal();
    private boolean clientBurning;
    private double clientTemp;

    private long maxWater;
    private long maxSteam;

    @Nullable
    private AABB deathZone;

    public FusionReactorMultiblockData(TileEntityFusionReactorBlock tile) {
        super(tile);
        //Default biome temp to the ambient temperature at the block we are at
        biomeAmbientTemp = HeatAPI.getAmbientTemp(tile.getLevel(), tile.getBlockPos());
        lastPlasmaTemperature = biomeAmbientTemp;
        lastCaseTemperature = biomeAmbientTemp;
        plasmaJournal.temperature = biomeAmbientTemp;
        chemicalTanks.add(deuteriumTank = VariableCapacityChemicalTank.input(this, MekanismGeneratorsConfig.generators.fusionFuelCapacity,
              chemical -> chemical.is(GeneratorTags.Chemicals.DEUTERIUM), this));
        chemicalTanks.add(tritiumTank = VariableCapacityChemicalTank.input(this, MekanismGeneratorsConfig.generators.fusionFuelCapacity,
              chemical -> chemical.is(GeneratorTags.Chemicals.TRITIUM), this));
        chemicalTanks.add(fuelTank = VariableCapacityChemicalTank.input(this, MekanismGeneratorsConfig.generators.fusionFuelCapacity,
              chemical -> chemical.is(GeneratorTags.Chemicals.FUSION_FUEL), createSaveAndComparator()));
        chemicalTanks.add(steamTank = VariableCapacityChemicalTank.output(this, this::getMaxSteam, chemical -> chemical.is(ChemicalIds.STEAM), this));
        fluidTanks.add(waterTank = VariableCapacityFluidTank.input(this, this::getMaxWater, fluid -> fluid.is(FluidIds.WATER), this));
        energyContainer = VariableCapacityEnergyContainer.output(MekanismGeneratorsConfig.generators.fusionEnergyCapacity, this);
        heatCapacitor = VariableHeatCapacitor.create(CASE_HEAT_CAPACITY, FusionReactorMultiblockData::getInverseConductionCoefficient, () -> INVERSE_INSULATION, () -> biomeAmbientTemp, this);
        inventorySlots.add(reactorSlot = BasicInventorySlot.at(ConstantPredicates.notExternal(), (itemType, automationType) -> {
            if (automationType.isInternal()) {
                return true;
            }
            ResourceHandler<ChemicalResource> handler = Capabilities.CHEMICAL.getCapability(ItemAccessUtils.sideEffectFreeAccess(itemType));
            return handler != null && ResourceHandlerUtil.isFull(handler);
        }, itemType -> itemType.has(GeneratorsDataComponents.REACTION_STARTER), this, 85, 39, Slot.Section.FUEL));
    }

    public static double burnTemperature() {
        return MekanismGeneratorsConfig.generators.fusionFuelBurnTemp.get();
    }

    @Override
    public IEnergyContainer energyContainer() {
        return energyContainer;
    }

    @Override
    protected IHeatCapacitor heatCapacitor() {
        return heatCapacitor;
    }

    @Override
    public void onCreated(Level world, TransactionContext transaction) {
        super.onCreated(world, transaction);
        biomeAmbientTemp = calculateAverageAmbientTemperature(world);
        deathZone = AABB.encapsulatingFullBlocks(getMinPos().offset(1, 1, 1), getMaxPos().offset(-1, -1, -1));
    }

    @Override
    public boolean allowsStructuralGuiAccess(TileEntityStructuralMultiblock multiblock) {
        return false;
    }

    @Override
    public void readUpdateTag(ValueInput input) {
        super.readUpdateTag(input);
        lastPlasmaTemperature = input.getDoubleOr(SerializationConstants.PLASMA_TEMP, biomeAmbientTemp);
        setBurning(input.getBooleanOr(SerializationConstants.BURNING, DEFAULT_BURNING));
    }

    @Override
    public void writeUpdateTag(ValueOutput output) {
        super.writeUpdateTag(output);
        output.putDouble(SerializationConstants.PLASMA_TEMP, getLastPlasmaTemp());
        output.putBoolean(SerializationConstants.BURNING, isBurning());
    }

    public void addTemperatureFromEnergyInput(long energyAdded, TransactionContext transaction) {
        if (energyAdded > 0) {
            long joulesAdded = energyAdded * MekanismGeneratorsConfig.generators.fusionJoulesPerEnergy.get();
            plasmaJournal.updateSnapshots(transaction);
            if (isBurning()) {
                plasmaJournal.temperature += (double) joulesAdded / PLASMA_HEAT_CAPACITY;
            } else {
                plasmaJournal.temperature += ((double) joulesAdded / PLASMA_HEAT_CAPACITY) * 10;
            }
        }
    }

    @Override
    public boolean tick(ServerLevel world) {
        boolean needsPacket = super.tick(world);
        int fuelBurned = 0;
        try (Transaction transaction = Transaction.openRoot()) {
            RegistryAccess registryAccess = world.registryAccess();
            //Only thermal transfer happens unless we're hot enough to burn.
            if (getPlasmaTemp() >= burnTemperature()) {
                ChemicalResource fusionFuel = ChemicalUtils.getResource(registryAccess, ChemicalIds.FUSION_FUEL);
                if (!fusionFuel.isEmpty()) {
                    //If we're not burning, yet we need a hohlraum to ignite
                    if (!isBurning()) {
                        vaporiseHohlraum(transaction, fusionFuel);
                    }

                    //Only inject fuel if we're burning
                    if (isBurning()) {
                        injectFuel(transaction, fusionFuel);
                        fuelBurned = burnFuel(transaction);
                    }
                }
                if (fuelBurned == 0) {
                    setBurning(false);
                }
            } else {
                setBurning(false);
            }
            if (lastBurned != fuelBurned) {
                lastBurned = fuelBurned;
            }

            //Perform the heat transfer calculations
            transferHeat(registryAccess, transaction);

            if (!energyOutputTargets.isEmpty() && !energyContainer.isEmpty()) {
                EnergyUtils.emit(getActiveOutputs(energyOutputTargets), energyContainer, transaction);
            }

            if (!chemicalOutputTargets.isEmpty() && !steamTank.isEmpty()) {
                ResourceUtils.emit(getActiveOutputs(chemicalOutputTargets), steamTank, transaction);
            }
            transaction.commit();
        }
        //Now that the root commit has been made and the plasma temp is finalized, update the temperatures for this tick
        updateTemperatures();

        if (isBurning()) {
            kill(world);
        }

        if (isBurning() != clientBurning || Math.abs(getLastPlasmaTemp() - clientTemp) > 1_000_000) {
            clientBurning = isBurning();
            clientTemp = getLastPlasmaTemp();
            needsPacket = true;
        }
        return needsPacket;
    }

    @Override
    protected void updateEjectors(ServerLevel level) {
        heatHandlers.clear();
        energyOutputTargets.clear();
        chemicalOutputTargets.clear();
        for (Map.Entry<BlockPos, ValveData> entry : valves.entrySet()) {
            TileEntityFusionReactorPort tile = WorldUtils.getTileEntity(TileEntityFusionReactorPort.class, level, entry.getKey());
            if (tile != null) {
                heatHandlers.add(tile);
                Direction side = entry.getValue().side;
                tile.addEnergyTargetCapability(level, energyOutputTargets, side);
                tile.addChemicalTargetCapability(level, chemicalOutputTargets, side);
            }
        }
    }

    public void updateTemperatures() {
        lastPlasmaTemperature = getPlasmaTemp();
        lastCaseTemperature = heatCapacitor.getTemperature();
    }

    private void kill(ServerLevel world) {
        if (deathZone != null && world.getRandom().nextInt() % SharedConstants.TICKS_PER_SECOND == 0) {
            DamageSource damageSource = GeneratorsDamageTypes.FUSION.source(world, deathZone.getCenter());
            for (Entity entity : world.getEntitiesOfClass(Entity.class, deathZone)) {
                entity.hurtServer(world, damageSource, 50_000F);
            }
        }
    }

    private void vaporiseHohlraum(TransactionContext transaction, ChemicalResource fuelType) {
        if (reactorSlot.resource().has(GeneratorsDataComponents.REACTION_STARTER)) {
            ResourceHandler<ChemicalResource> handler = AutomatedResourceHandler.manual(Capabilities.CHEMICAL.getCapability(reactorSlot.asItemAccess()));
            if (handler != null && ResourceHandlerUtil.isFull(handler)) {
                //Validate that the handler has some fusion fuel in it
                try (Transaction subTransaction = Transaction.open(transaction)) {
                    int needed = fuelTank.getNeededAsInt(ChemicalResource.EMPTY);
                    int availableFuel = needed == 0 ? 0 : handler.extract(fuelType, needed, subTransaction);
                    //If we don't need any fuel, we can't try to transfer any, so just work
                    if (needed == 0 || availableFuel > 0 && fuelTank.insert(fuelType, availableFuel, subTransaction, AutomationType.INTERNAL) == availableFuel) {
                        ContainerType.ITEM.clearContents(reactorSlot, subTransaction);
                        setBurning(true);
                        subTransaction.commit();
                    }
                }
            }
        }
    }

    private void injectFuel(TransactionContext transaction, ChemicalResource fuelType) {
        int amountNeeded = fuelTank.getNeededAsInt(fuelType);
        int amountAvailable = 2 * Math.min(deuteriumTank.amountAsInt(), tritiumTank.amountAsInt());
        int amountToInject = Math.min(amountNeeded, Math.min(amountAvailable, injectionRate));
        amountToInject -= amountToInject % 2;
        int injectingAmount = amountToInject / 2;
        if (injectingAmount > 0) {
            try (Transaction subTransaction = Transaction.open(transaction)) {
                //Note: We don't have to validate if the deuterium or tritium resources are empty, as if either is, then the injecting amount will be zero
                if (deuteriumTank.extract(deuteriumTank.resource(), injectingAmount, subTransaction, AutomationType.MANUAL) == injectingAmount &&
                    tritiumTank.extract(tritiumTank.resource(), injectingAmount, subTransaction, AutomationType.MANUAL) == injectingAmount &&
                    fuelTank.insert(fuelType, amountToInject, subTransaction, AutomationType.MANUAL) == amountToInject) {
                    //Only inject if we actually are able to transfer the proper amounts
                    subTransaction.commit();
                }
            }
        }
    }

    private int burnFuel(TransactionContext transaction) {
        ChemicalResource fuel = fuelTank.resource();
        if (fuel.isEmpty()) {
            //Nothing to burn
            return 0;
        }
        int fuelBurned = Math.clamp(MathUtils.clampToInt((getPlasmaTemp() - burnTemperature()) * BURN_RATIO), 0, fuelTank.amountAsInt());
        int fuelUsed = fuelTank.extract(fuel, fuelBurned, transaction, AutomationType.INTERNAL);
        if (fuelUsed < fuelBurned) {//Failed to actually burn anything
            return 0;
        }
        plasmaJournal.updateSnapshots(transaction);
        plasmaJournal.temperature += MathUtils.multiplyClamped(MekanismGeneratorsConfig.generators.energyPerFusionFuel.get(), fuelBurned) / (double) PLASMA_HEAT_CAPACITY;
        return fuelBurned;
    }

    private void transferHeat(RegistryAccess registryAccess, TransactionContext transaction) {
        //Transfer from plasma to casing
        double plasmaCaseHeat = PLASMA_CASE_CONDUCTIVITY * (getPlasmaTemp() - heatCapacitor.getTemperature());
        if (Math.abs(plasmaCaseHeat) > HeatAPI.EPSILON) {
            plasmaJournal.updateSnapshots(transaction);
            plasmaJournal.temperature -= plasmaCaseHeat / PLASMA_HEAT_CAPACITY;
            heatCapacitor.handleHeat(plasmaCaseHeat, transaction);
        }

        //Transfer from casing to water if necessary
        double lostToWater = 0;
        if (!waterTank.isEmpty()) {
            double caseWaterHeat = MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() * (heatCapacitor.getTemperature() - biomeAmbientTemp);
            if (caseWaterHeat > HeatAPI.EPSILON) {
                ChemicalResource steam = ChemicalUtils.getResource(registryAccess, ChemicalIds.STEAM);
                if (!steam.isEmpty()) {//Validate a datapack didn't remove steam as a chemical
                    try (Transaction subTransaction = Transaction.open(transaction)) {
                        int waterToVaporize = (int) (HeatUtils.getSteamEnergyEfficiency() * caseWaterHeat / HeatUtils.getWaterThermalEnthalpy());
                        int vaporized = waterTank.extract(waterTank.resource(), Math.min(waterToVaporize, steamTank.getNeededAsInt(steam)), subTransaction, AutomationType.INTERNAL);
                        if (vaporized > 0) {
                            //Note: We don't validate the full amount could be inserted as we allow venting the excess steam
                            steamTank.insert(steam, vaporized, subTransaction, AutomationType.INTERNAL);
                            lostToWater = vaporized * HeatUtils.getWaterThermalEnthalpy() / HeatUtils.getSteamEnergyEfficiency();
                            heatCapacitor.handleHeat(-lostToWater, subTransaction);
                            subTransaction.commit();
                        }
                    }
                }
            }
        }

        //HeatTransfer heatTransfer = simulate(transaction);
        //lastEnvironmentLoss = heatTransfer.environmentTransfer();
        //lastTransferLoss = heatTransfer.adjacentTransfer();
        lastTransferLoss = simulateAdjacent(transaction) + lostToWater;
        lastEnvironmentLoss = 0;

        //Passive energy generation
        double caseAirHeat = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get() * (heatCapacitor.getTemperature() - biomeAmbientTemp);
        if (Math.abs(caseAirHeat) > HeatAPI.EPSILON) {
            heatCapacitor.handleHeat(-caseAirHeat, transaction);
            lastEnvironmentLoss = caseAirHeat;
            int powerGen = Math.max(0, calculatePassiveGen(caseAirHeat));
            lastPassiveGen = powerGen;
            if (powerGen > 0) {
                energyContainer.insert(powerGen, transaction, AutomationType.INTERNAL);
            }
        } else {
            lastPassiveGen = 0;
        }
    }

    private static int calculatePassiveGen(double lostToAir) {
        double thermocoupleHandledHeat = lostToAir * MekanismGeneratorsConfig.generators.fusionThermocoupleEfficiency.get();
        double ratioTo98Burn = thermocoupleHandledHeat / DEFAULT_AIR_COOL_MAX_THERMOCOUPLE_AT_98;
        return MathUtils.clampToInt(ratioTo98Burn * MekanismGeneratorsConfig.generators.fusionMaxPassiveGen.get());
    }

    public int getLastPassiveGen() {
        return lastPassiveGen;
    }

    @Override
    public HeatTransfer simulate(TransactionContext transaction) {
        throw new UnsupportedOperationException("I'm special");
    }

    @Override
    public double simulateAdjacent(TransactionContext transaction) {
        double adjacentTransfer = 0;
        for (ITileHeatHandler source : heatHandlers) {
            adjacentTransfer += source.simulateAdjacent(transaction);
        }
        return adjacentTransfer;
    }

    @ComputerMethod(nameOverride = "getPlasmaTemperature")
    public double getLastPlasmaTemp() {
        return lastPlasmaTemperature;
    }

    @ComputerMethod(nameOverride = "getCaseTemperature")
    public double getLastCaseTemp() {
        return lastCaseTemperature;
    }

    public double getPlasmaTemp() {
        return plasmaJournal.temperature;
    }

    public void setPlasmaTemp(double temp, TransactionContext transaction) {
        plasmaJournal.updateSnapshots(transaction);
        plasmaJournal.temperature = temp;
    }

    @ComputerMethod
    public int getInjectionRate() {
        return injectionRate;
    }

    //Note: This method is called by the container sync stuff
    public void setInjectionRate(int rate) {
        setInjectionRate(rate, null);
    }

    public void setInjectionRate(int rate, @Nullable TransactionContext transaction) {
        if (injectionRate != rate) {
            injectionRate = rate;
            maxWater = injectionRate * MekanismGeneratorsConfig.generators.fusionWaterPerInjection.get();
            maxSteam = injectionRate * MekanismGeneratorsConfig.generators.fusionSteamPerInjection.get();
            if (!isClientSide()) {
                ContainerType.FLUID.clampContents(waterTank, transaction);
                ContainerType.CHEMICAL.clampContents(steamTank, transaction);
                markForSave();
            }
        }
    }

    private long getMaxWater() {
        return maxWater;
    }

    private long getMaxSteam() {
        return maxSteam;
    }

    @ComputerMethod(nameOverride = "isIgnited", methodDescription = "Checks if a reaction is occurring.")
    public boolean isBurning() {
        return burning;
    }

    public void setBurning(boolean burn) {
        if (burning != burn) {
            burning = burn;
            markForSave();
        }
    }

    @Override
    protected int getMultiblockRedstoneLevel() {
        return ContainerType.CHEMICAL.getRedstoneSignalFromContainer(fuelTank);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public int getMinInjectionRate(boolean active) {
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
        double aMin = burnTemperature() * BURN_RATIO * PLASMA_CASE_CONDUCTIVITY * (k + caseAirConductivity) /
                      (MekanismGeneratorsConfig.generators.energyPerFusionFuel.get() * BURN_RATIO * (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) -
                       PLASMA_CASE_CONDUCTIVITY * (k + caseAirConductivity));
        return 2 * Mth.ceil(aMin / 2D);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getMaxPlasmaTemperature(boolean active) {
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
        int injectionRate = Math.max(this.injectionRate, lastBurned);
        return injectionRate * MekanismGeneratorsConfig.generators.energyPerFusionFuel.get() / PLASMA_CASE_CONDUCTIVITY *
               (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) / (k + caseAirConductivity);
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getMaxCasingTemperature(boolean active) {
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        int injectionRate = Math.max(this.injectionRate, lastBurned);
        return MathUtils.multiplyClamped(MekanismGeneratorsConfig.generators.energyPerFusionFuel.get(), injectionRate)
               / (k + MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get());
    }

    @ComputerMethod(methodDescription = "true -> water cooled, false -> air cooled")
    public double getIgnitionTemperature(boolean active) {
        double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0;
        double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
        double energyPerFusionFuel = MekanismGeneratorsConfig.generators.energyPerFusionFuel.get();
        return burnTemperature() * energyPerFusionFuel * BURN_RATIO * (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) /
               (energyPerFusionFuel * BURN_RATIO * (PLASMA_CASE_CONDUCTIVITY + k + caseAirConductivity) - PLASMA_CASE_CONDUCTIVITY * (k + caseAirConductivity));
    }

    @ComputerMethod(nameOverride = "getPassiveGeneration")//todo - 26.4: decide if the computer method should be renamed
    public long getMaxPassiveGeneration(boolean active) {
        double temperature = getMaxCasingTemperature(active);

        double caseAirHeat = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get() * (temperature - biomeAmbientTemp);

        return calculatePassiveGen(caseAirHeat);
    }

    public int getSteamPerTick(boolean current) {
        double temperature = current ? getLastCaseTemp() : getMaxCasingTemperature(true);
        return MathUtils.clampToInt(HeatUtils.getSteamEnergyEfficiency() * MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() * temperature / HeatUtils.getWaterThermalEnthalpy());
    }

    private static double getInverseConductionCoefficient() {
        return 1 / MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
    }

    //Computer related methods
    @ComputerMethod(nameOverride = "setInjectionRate")
    void computerSetInjectionRate(int rate) throws ComputerException {
        if (rate < 0 || rate > MAX_INJECTION) {
            //Validate bounds even though we can clamp
            throw new ComputerException("Injection Rate '%d' is out of range must be an even number between 0 and %d. (Inclusive)", rate, MAX_INJECTION);
        } else if (rate % 2 != 0) {
            //Validate it is even
            throw new ComputerException("Injection Rate '%d' must be an even number between 0 and %d. (Inclusive)", rate, MAX_INJECTION);
        }
        setInjectionRate(rate);
    }

    @ComputerMethod
    long getProductionRate() {
        return getLastPassiveGen();
    }
    //End computer related methods

    private class PlasmaJournal extends SnapshotJournal<Double> {

        private double temperature;

        @Override
        protected Double createSnapshot() {
            return temperature;
        }

        @Override
        protected void revertToSnapshot(Double snapshot) {
            temperature = snapshot;
        }

        @Override
        protected void onRootCommit(Double originalState) {
            super.onRootCommit(originalState);
            if (!Mth.equal(originalState, temperature)) {
                markForSave();
            }
        }
    }
}
