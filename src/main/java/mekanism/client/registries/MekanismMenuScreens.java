package mekanism.client.registries;

import mekanism.client.gui.GuiBoilerStats;
import mekanism.client.gui.GuiChemicalTank;
import mekanism.client.gui.GuiDimensionalStabilizer;
import mekanism.client.gui.GuiDynamicTank;
import mekanism.client.gui.GuiEnergyCube;
import mekanism.client.gui.GuiFluidTank;
import mekanism.client.gui.GuiInductionMatrix;
import mekanism.client.gui.GuiLaserAmplifier;
import mekanism.client.gui.GuiLaserTractorBeam;
import mekanism.client.gui.GuiLogisticalSorter;
import mekanism.client.gui.GuiMatrixStats;
import mekanism.client.gui.GuiModificationStation;
import mekanism.client.gui.GuiModuleTweaker;
import mekanism.client.gui.GuiPersonalStorageTile;
import mekanism.client.gui.GuiQuantumEntangloporter;
import mekanism.client.gui.GuiSPS;
import mekanism.client.gui.GuiSecurityDesk;
import mekanism.client.gui.GuiTeleporter;
import mekanism.client.gui.GuiThermalEvaporationController;
import mekanism.client.gui.GuiThermoelectricBoiler;
import mekanism.client.gui.item.GuiDictionary;
import mekanism.client.gui.item.GuiPersonalStorageItem;
import mekanism.client.gui.item.GuiPortableTeleporter;
import mekanism.client.gui.item.GuiSeismicReader;
import mekanism.client.gui.machine.GuiAdvancedElectricMachine;
import mekanism.client.gui.machine.GuiAntiprotonicNucleosynthesizer;
import mekanism.client.gui.machine.GuiChemicalCrystallizer;
import mekanism.client.gui.machine.GuiChemicalDissolutionChamber;
import mekanism.client.gui.machine.GuiChemicalInfuser;
import mekanism.client.gui.machine.GuiChemicalOxidizer;
import mekanism.client.gui.machine.GuiChemicalWasher;
import mekanism.client.gui.machine.GuiCombiner;
import mekanism.client.gui.machine.GuiDigitalMiner;
import mekanism.client.gui.machine.GuiDigitalMinerConfig;
import mekanism.client.gui.machine.GuiElectricMachine;
import mekanism.client.gui.machine.GuiElectricPump;
import mekanism.client.gui.machine.GuiElectrolyticSeparator;
import mekanism.client.gui.machine.GuiFactory;
import mekanism.client.gui.machine.GuiFluidicPlenisher;
import mekanism.client.gui.machine.GuiFormulaicAssemblicator;
import mekanism.client.gui.machine.GuiFuelwoodHeater;
import mekanism.client.gui.machine.GuiIsotopicCentrifuge;
import mekanism.client.gui.machine.GuiMetallurgicInfuser;
import mekanism.client.gui.machine.GuiNutritionalLiquifier;
import mekanism.client.gui.machine.GuiOredictionificator;
import mekanism.client.gui.machine.GuiPRC;
import mekanism.client.gui.machine.GuiPaintingMachine;
import mekanism.client.gui.machine.GuiPigmentExtractor;
import mekanism.client.gui.machine.GuiPigmentMixer;
import mekanism.client.gui.machine.GuiPrecisionSawmill;
import mekanism.client.gui.machine.GuiResistiveHeater;
import mekanism.client.gui.machine.GuiRotaryCondensentrator;
import mekanism.client.gui.machine.GuiSeismicVibrator;
import mekanism.client.gui.machine.GuiSolarNeutronActivator;
import mekanism.client.gui.qio.GuiPortableQIODashboard;
import mekanism.client.gui.qio.GuiQIODashboard;
import mekanism.client.gui.qio.GuiQIODriveArray;
import mekanism.client.gui.qio.GuiQIOExporter;
import mekanism.client.gui.qio.GuiQIOImporter;
import mekanism.client.gui.qio.GuiQIOItemFrequencySelect;
import mekanism.client.gui.qio.GuiQIORedstoneAdapter;
import mekanism.client.gui.qio.GuiQIOTileFrequencySelect;
import mekanism.client.gui.robit.GuiRobitCrafting;
import mekanism.client.gui.robit.GuiRobitInventory;
import mekanism.client.gui.robit.GuiRobitMain;
import mekanism.client.gui.robit.GuiRobitRepair;
import mekanism.client.gui.robit.GuiRobitSmelting;
import mekanism.client.registration.MenuScreenDeferredRegister;
import mekanism.common.Mekanism;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import mekanism.common.inventory.container.entity.robit.CraftingRobitContainer;
import mekanism.common.inventory.container.entity.robit.MainRobitContainer;
import mekanism.common.inventory.container.entity.robit.RepairRobitContainer;
import mekanism.common.inventory.container.entity.robit.RobitContainer;
import mekanism.common.inventory.container.item.DictionaryContainer;
import mekanism.common.inventory.container.item.PersonalStorageItemContainer;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.item.PortableTeleporterContainer;
import mekanism.common.inventory.container.item.QIOFrequencySelectItemContainer;
import mekanism.common.inventory.container.item.SeismicReaderContainer;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.container.tile.FactoryContainer;
import mekanism.common.inventory.container.tile.FormulaicAssemblicatorContainer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registries.MekanismContainerTypes;
import mekanism.common.tile.TileEntityChemicalTank;
import mekanism.common.tile.TileEntityEnergyCube;
import mekanism.common.tile.TileEntityFluidTank;
import mekanism.common.tile.TileEntityLogisticalSorter;
import mekanism.common.tile.TileEntityModificationStation;
import mekanism.common.tile.TileEntityPersonalStorage;
import mekanism.common.tile.TileEntityQuantumEntangloporter;
import mekanism.common.tile.TileEntitySecurityDesk;
import mekanism.common.tile.TileEntityTeleporter;
import mekanism.common.tile.laser.TileEntityLaserAmplifier;
import mekanism.common.tile.laser.TileEntityLaserTractorBeam;
import mekanism.common.tile.machine.TileEntityAntiprotonicNucleosynthesizer;
import mekanism.common.tile.machine.TileEntityChemicalCrystallizer;
import mekanism.common.tile.machine.TileEntityChemicalDissolutionChamber;
import mekanism.common.tile.machine.TileEntityChemicalInfuser;
import mekanism.common.tile.machine.TileEntityChemicalInjectionChamber;
import mekanism.common.tile.machine.TileEntityChemicalOxidizer;
import mekanism.common.tile.machine.TileEntityChemicalWasher;
import mekanism.common.tile.machine.TileEntityCombiner;
import mekanism.common.tile.machine.TileEntityCrusher;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.machine.TileEntityDimensionalStabilizer;
import mekanism.common.tile.machine.TileEntityElectricPump;
import mekanism.common.tile.machine.TileEntityElectrolyticSeparator;
import mekanism.common.tile.machine.TileEntityEnergizedSmelter;
import mekanism.common.tile.machine.TileEntityEnrichmentChamber;
import mekanism.common.tile.machine.TileEntityFluidicPlenisher;
import mekanism.common.tile.machine.TileEntityFuelwoodHeater;
import mekanism.common.tile.machine.TileEntityIsotopicCentrifuge;
import mekanism.common.tile.machine.TileEntityMetallurgicInfuser;
import mekanism.common.tile.machine.TileEntityNutritionalLiquifier;
import mekanism.common.tile.machine.TileEntityOredictionificator;
import mekanism.common.tile.machine.TileEntityOsmiumCompressor;
import mekanism.common.tile.machine.TileEntityPaintingMachine;
import mekanism.common.tile.machine.TileEntityPigmentExtractor;
import mekanism.common.tile.machine.TileEntityPigmentMixer;
import mekanism.common.tile.machine.TileEntityPrecisionSawmill;
import mekanism.common.tile.machine.TileEntityPressurizedReactionChamber;
import mekanism.common.tile.machine.TileEntityPurificationChamber;
import mekanism.common.tile.machine.TileEntityResistiveHeater;
import mekanism.common.tile.machine.TileEntityRotaryCondensentrator;
import mekanism.common.tile.machine.TileEntitySeismicVibrator;
import mekanism.common.tile.machine.TileEntitySolarNeutronActivator;
import mekanism.common.tile.multiblock.TileEntityBoilerCasing;
import mekanism.common.tile.multiblock.TileEntityDynamicTank;
import mekanism.common.tile.multiblock.TileEntityInductionCasing;
import mekanism.common.tile.multiblock.TileEntitySPSCasing;
import mekanism.common.tile.multiblock.TileEntityThermalEvaporationController;
import mekanism.common.tile.qio.TileEntityQIOComponent;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import mekanism.common.tile.qio.TileEntityQIOExporter;
import mekanism.common.tile.qio.TileEntityQIOImporter;
import mekanism.common.tile.qio.TileEntityQIORedstoneAdapter;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;

public class MekanismMenuScreens {

    private MekanismMenuScreens() {
    }

    public static final MenuScreenDeferredRegister SCREENS = new MenuScreenDeferredRegister(Mekanism.MODID);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<ModuleTweakerContainer, GuiModuleTweaker>> MODULE_TWEAKER =
          SCREENS.register(MekanismContainerTypes.MODULE_TWEAKER, GuiModuleTweaker::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<DictionaryContainer, GuiDictionary>> DICTIONARY =
          SCREENS.register(MekanismContainerTypes.DICTIONARY, GuiDictionary::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<PortableTeleporterContainer, GuiPortableTeleporter>> PORTABLE_TELEPORTER =
          SCREENS.register(MekanismContainerTypes.PORTABLE_TELEPORTER, GuiPortableTeleporter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<SeismicReaderContainer, GuiSeismicReader>> SEISMIC_READER =
          SCREENS.register(MekanismContainerTypes.SEISMIC_READER, GuiSeismicReader::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<QIOFrequencySelectItemContainer, GuiQIOItemFrequencySelect>> QIO_FREQUENCY_SELECT_ITEM =
          SCREENS.register(MekanismContainerTypes.QIO_FREQUENCY_SELECT_ITEM, GuiQIOItemFrequencySelect::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<PortableQIODashboardContainer, GuiPortableQIODashboard>> PORTABLE_QIO_DASHBOARD =
          SCREENS.register(MekanismContainerTypes.PORTABLE_QIO_DASHBOARD, GuiPortableQIODashboard::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MainRobitContainer, GuiRobitMain>> MAIN_ROBIT =
          SCREENS.register(MekanismContainerTypes.MAIN_ROBIT, GuiRobitMain::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<RobitContainer, GuiRobitInventory>> INVENTORY_ROBIT =
          SCREENS.register(MekanismContainerTypes.INVENTORY_ROBIT, GuiRobitInventory::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<RobitContainer, GuiRobitSmelting>> SMELTING_ROBIT =
          SCREENS.register(MekanismContainerTypes.SMELTING_ROBIT, GuiRobitSmelting::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<CraftingRobitContainer, GuiRobitCrafting>> CRAFTING_ROBIT =
          SCREENS.register(MekanismContainerTypes.CRAFTING_ROBIT, GuiRobitCrafting::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<RepairRobitContainer, GuiRobitRepair>> REPAIR_ROBIT =
          SCREENS.register(MekanismContainerTypes.REPAIR_ROBIT, GuiRobitRepair::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalCrystallizer>, GuiChemicalCrystallizer>> CHEMICAL_CRYSTALLIZER =
          SCREENS.register(MekanismContainerTypes.CHEMICAL_CRYSTALLIZER, GuiChemicalCrystallizer::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalDissolutionChamber>, GuiChemicalDissolutionChamber>> CHEMICAL_DISSOLUTION_CHAMBER =
          SCREENS.register(MekanismContainerTypes.CHEMICAL_DISSOLUTION_CHAMBER, GuiChemicalDissolutionChamber::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalInfuser>, GuiChemicalInfuser>> CHEMICAL_INFUSER =
          SCREENS.register(MekanismContainerTypes.CHEMICAL_INFUSER, GuiChemicalInfuser::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalInjectionChamber>, GuiAdvancedElectricMachine<TileEntityChemicalInjectionChamber, MekanismTileContainer<TileEntityChemicalInjectionChamber>>>> CHEMICAL_INJECTION_CHAMBER =
          SCREENS.registerAdvancedElectric(MekanismContainerTypes.CHEMICAL_INJECTION_CHAMBER);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalOxidizer>, GuiChemicalOxidizer>> CHEMICAL_OXIDIZER =
          SCREENS.register(MekanismContainerTypes.CHEMICAL_OXIDIZER, GuiChemicalOxidizer::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalWasher>, GuiChemicalWasher>> CHEMICAL_WASHER =
          SCREENS.register(MekanismContainerTypes.CHEMICAL_WASHER, GuiChemicalWasher::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityCombiner>, GuiCombiner>> COMBINER =
          SCREENS.register(MekanismContainerTypes.COMBINER, GuiCombiner::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityCrusher>, GuiElectricMachine<TileEntityCrusher, MekanismTileContainer<TileEntityCrusher>>>> CRUSHER =
          SCREENS.registerElectric(MekanismContainerTypes.CRUSHER);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityDigitalMiner>, GuiDigitalMiner>> DIGITAL_MINER =
          SCREENS.register(MekanismContainerTypes.DIGITAL_MINER, GuiDigitalMiner::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityDynamicTank>, GuiDynamicTank>> DYNAMIC_TANK =
          SCREENS.register(MekanismContainerTypes.DYNAMIC_TANK, GuiDynamicTank::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityElectricPump>, GuiElectricPump>> ELECTRIC_PUMP =
          SCREENS.register(MekanismContainerTypes.ELECTRIC_PUMP, GuiElectricPump::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityElectrolyticSeparator>, GuiElectrolyticSeparator>> ELECTROLYTIC_SEPARATOR =
          SCREENS.register(MekanismContainerTypes.ELECTROLYTIC_SEPARATOR, GuiElectrolyticSeparator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityEnergizedSmelter>, GuiElectricMachine<TileEntityEnergizedSmelter, MekanismTileContainer<TileEntityEnergizedSmelter>>>> ENERGIZED_SMELTER =
          SCREENS.registerElectric(MekanismContainerTypes.ENERGIZED_SMELTER);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityEnrichmentChamber>, GuiElectricMachine<TileEntityEnrichmentChamber, MekanismTileContainer<TileEntityEnrichmentChamber>>>> ENRICHMENT_CHAMBER =
          SCREENS.registerElectric(MekanismContainerTypes.ENRICHMENT_CHAMBER);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityFluidicPlenisher>, GuiFluidicPlenisher>> FLUIDIC_PLENISHER =
          SCREENS.register(MekanismContainerTypes.FLUIDIC_PLENISHER, GuiFluidicPlenisher::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<FormulaicAssemblicatorContainer, GuiFormulaicAssemblicator>> FORMULAIC_ASSEMBLICATOR =
          SCREENS.register(MekanismContainerTypes.FORMULAIC_ASSEMBLICATOR, GuiFormulaicAssemblicator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityFuelwoodHeater>, GuiFuelwoodHeater>> FUELWOOD_HEATER =
          SCREENS.register(MekanismContainerTypes.FUELWOOD_HEATER, GuiFuelwoodHeater::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityLaserAmplifier>, GuiLaserAmplifier>> LASER_AMPLIFIER =
          SCREENS.register(MekanismContainerTypes.LASER_AMPLIFIER, GuiLaserAmplifier::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityLaserTractorBeam>, GuiLaserTractorBeam>> LASER_TRACTOR_BEAM =
          SCREENS.register(MekanismContainerTypes.LASER_TRACTOR_BEAM, GuiLaserTractorBeam::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityMetallurgicInfuser>, GuiMetallurgicInfuser>> METALLURGIC_INFUSER =
          SCREENS.register(MekanismContainerTypes.METALLURGIC_INFUSER, GuiMetallurgicInfuser::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityOredictionificator>, GuiOredictionificator>> OREDICTIONIFICATOR =
          SCREENS.register(MekanismContainerTypes.OREDICTIONIFICATOR, GuiOredictionificator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityOsmiumCompressor>, GuiAdvancedElectricMachine<TileEntityOsmiumCompressor, MekanismTileContainer<TileEntityOsmiumCompressor>>>> OSMIUM_COMPRESSOR =
          SCREENS.registerAdvancedElectric(MekanismContainerTypes.OSMIUM_COMPRESSOR);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPrecisionSawmill>, GuiPrecisionSawmill>> PRECISION_SAWMILL =
          SCREENS.register(MekanismContainerTypes.PRECISION_SAWMILL, GuiPrecisionSawmill::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPressurizedReactionChamber>, GuiPRC>> PRESSURIZED_REACTION_CHAMBER =
          SCREENS.register(MekanismContainerTypes.PRESSURIZED_REACTION_CHAMBER, GuiPRC::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPurificationChamber>, GuiAdvancedElectricMachine<TileEntityPurificationChamber, MekanismTileContainer<TileEntityPurificationChamber>>>> PURIFICATION_CHAMBER =
          SCREENS.registerAdvancedElectric(MekanismContainerTypes.PURIFICATION_CHAMBER);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityQuantumEntangloporter>, GuiQuantumEntangloporter>> QUANTUM_ENTANGLOPORTER =
          SCREENS.register(MekanismContainerTypes.QUANTUM_ENTANGLOPORTER, GuiQuantumEntangloporter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityResistiveHeater>, GuiResistiveHeater>> RESISTIVE_HEATER =
          SCREENS.register(MekanismContainerTypes.RESISTIVE_HEATER, GuiResistiveHeater::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityRotaryCondensentrator>, GuiRotaryCondensentrator>> ROTARY_CONDENSENTRATOR =
          SCREENS.register(MekanismContainerTypes.ROTARY_CONDENSENTRATOR, GuiRotaryCondensentrator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntitySecurityDesk>, GuiSecurityDesk>> SECURITY_DESK =
          SCREENS.register(MekanismContainerTypes.SECURITY_DESK, GuiSecurityDesk::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityModificationStation>, GuiModificationStation>> MODIFICATION_STATION =
          SCREENS.register(MekanismContainerTypes.MODIFICATION_STATION, GuiModificationStation::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityIsotopicCentrifuge>, GuiIsotopicCentrifuge>> ISOTOPIC_CENTRIFUGE =
          SCREENS.register(MekanismContainerTypes.ISOTOPIC_CENTRIFUGE, GuiIsotopicCentrifuge::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityNutritionalLiquifier>, GuiNutritionalLiquifier>> NUTRITIONAL_LIQUIFIER =
          SCREENS.register(MekanismContainerTypes.NUTRITIONAL_LIQUIFIER, GuiNutritionalLiquifier::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityAntiprotonicNucleosynthesizer>, GuiAntiprotonicNucleosynthesizer>> ANTIPROTONIC_NUCLEOSYNTHESIZER =
          SCREENS.register(MekanismContainerTypes.ANTIPROTONIC_NUCLEOSYNTHESIZER, GuiAntiprotonicNucleosynthesizer::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPigmentExtractor>, GuiPigmentExtractor>> PIGMENT_EXTRACTOR =
          SCREENS.register(MekanismContainerTypes.PIGMENT_EXTRACTOR, GuiPigmentExtractor::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPigmentMixer>, GuiPigmentMixer>> PIGMENT_MIXER =
          SCREENS.register(MekanismContainerTypes.PIGMENT_MIXER, GuiPigmentMixer::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPaintingMachine>, GuiPaintingMachine>> PAINTING_MACHINE =
          SCREENS.register(MekanismContainerTypes.PAINTING_MACHINE, GuiPaintingMachine::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntitySeismicVibrator>, GuiSeismicVibrator>> SEISMIC_VIBRATOR =
          SCREENS.register(MekanismContainerTypes.SEISMIC_VIBRATOR, GuiSeismicVibrator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntitySolarNeutronActivator>, GuiSolarNeutronActivator>> SOLAR_NEUTRON_ACTIVATOR =
          SCREENS.register(MekanismContainerTypes.SOLAR_NEUTRON_ACTIVATOR, GuiSolarNeutronActivator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityTeleporter>, GuiTeleporter>> TELEPORTER =
          SCREENS.register(MekanismContainerTypes.TELEPORTER, GuiTeleporter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityThermalEvaporationController>, GuiThermalEvaporationController>> THERMAL_EVAPORATION_CONTROLLER =
          SCREENS.register(MekanismContainerTypes.THERMAL_EVAPORATION_CONTROLLER, GuiThermalEvaporationController::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityQIODriveArray>, GuiQIODriveArray>> QIO_DRIVE_ARRAY =
          SCREENS.register(MekanismContainerTypes.QIO_DRIVE_ARRAY, GuiQIODriveArray::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<QIODashboardContainer, GuiQIODashboard>> QIO_DASHBOARD =
          SCREENS.register(MekanismContainerTypes.QIO_DASHBOARD, GuiQIODashboard::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityQIOImporter>, GuiQIOImporter>> QIO_IMPORTER =
          SCREENS.register(MekanismContainerTypes.QIO_IMPORTER, GuiQIOImporter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityQIOExporter>, GuiQIOExporter>> QIO_EXPORTER =
          SCREENS.register(MekanismContainerTypes.QIO_EXPORTER, GuiQIOExporter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityQIORedstoneAdapter>, GuiQIORedstoneAdapter>> QIO_REDSTONE_ADAPTER =
          SCREENS.register(MekanismContainerTypes.QIO_REDSTONE_ADAPTER, GuiQIORedstoneAdapter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntitySPSCasing>, GuiSPS>> SPS =
          SCREENS.register(MekanismContainerTypes.SPS, GuiSPS::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityDimensionalStabilizer>, GuiDimensionalStabilizer>> DIMENSIONAL_STABILIZER =
          SCREENS.register(MekanismContainerTypes.DIMENSIONAL_STABILIZER, GuiDimensionalStabilizer::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<FactoryContainer, GuiFactory>> FACTORY =
          SCREENS.register(MekanismContainerTypes.FACTORY, GuiFactory::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityChemicalTank>, GuiChemicalTank>> CHEMICAL_TANK =
          SCREENS.register(MekanismContainerTypes.CHEMICAL_TANK, GuiChemicalTank::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityFluidTank>, GuiFluidTank>> FLUID_TANK =
          SCREENS.register(MekanismContainerTypes.FLUID_TANK, GuiFluidTank::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityEnergyCube>, GuiEnergyCube>> ENERGY_CUBE =
          SCREENS.register(MekanismContainerTypes.ENERGY_CUBE, GuiEnergyCube::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityInductionCasing>, GuiInductionMatrix>> INDUCTION_MATRIX =
          SCREENS.register(MekanismContainerTypes.INDUCTION_MATRIX, GuiInductionMatrix::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityBoilerCasing>, GuiThermoelectricBoiler>> THERMOELECTRIC_BOILER =
          SCREENS.register(MekanismContainerTypes.THERMOELECTRIC_BOILER, GuiThermoelectricBoiler::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<PersonalStorageItemContainer, GuiPersonalStorageItem>> PERSONAL_STORAGE_ITEM =
          SCREENS.register(MekanismContainerTypes.PERSONAL_STORAGE_ITEM, GuiPersonalStorageItem::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityPersonalStorage>, GuiPersonalStorageTile>> PERSONAL_STORAGE_BLOCK =
          SCREENS.register(MekanismContainerTypes.PERSONAL_STORAGE_BLOCK, GuiPersonalStorageTile::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityDigitalMiner>, GuiDigitalMinerConfig>> DIGITAL_MINER_CONFIG =
          SCREENS.register(MekanismContainerTypes.DIGITAL_MINER_CONFIG, GuiDigitalMinerConfig::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityLogisticalSorter>, GuiLogisticalSorter>> LOGISTICAL_SORTER =
          SCREENS.register(MekanismContainerTypes.LOGISTICAL_SORTER, GuiLogisticalSorter::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityQIOComponent>, GuiQIOTileFrequencySelect>> QIO_FREQUENCY_SELECT_TILE =
          SCREENS.register(MekanismContainerTypes.QIO_FREQUENCY_SELECT_TILE, GuiQIOTileFrequencySelect::new);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityBoilerCasing>, GuiBoilerStats>> BOILER_STATS =
          SCREENS.register(MekanismContainerTypes.BOILER_STATS, GuiBoilerStats::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityInductionCasing>, GuiMatrixStats>> MATRIX_STATS =
          SCREENS.register(MekanismContainerTypes.MATRIX_STATS, GuiMatrixStats::new);
}