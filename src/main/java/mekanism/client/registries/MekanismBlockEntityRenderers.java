package mekanism.client.registries;

import mekanism.client.registration.BlockEntityRendererDeferredRegister;
import mekanism.client.render.tileentity.RenderBin;
import mekanism.client.render.tileentity.RenderBin.BinRenderState;
import mekanism.client.render.tileentity.RenderDigitalMiner;
import mekanism.client.render.tileentity.RenderDigitalMiner.DigitalMinerRenderState;
import mekanism.client.render.tileentity.RenderDimensionalStabilizer;
import mekanism.client.render.tileentity.RenderDimensionalStabilizer.StabilizerRenderState;
import mekanism.client.render.tileentity.RenderDynamicTank;
import mekanism.client.render.tileentity.RenderDynamicTank.DynamicTankRenderState;
import mekanism.client.render.tileentity.RenderEnergyCube;
import mekanism.client.render.tileentity.RenderEnergyCube.EnergyCubeRenderState;
import mekanism.client.render.tileentity.RenderFluidTank;
import mekanism.client.render.tileentity.RenderFluidTank.FluidTankRenderState;
import mekanism.client.render.tileentity.RenderIndustrialAlarm;
import mekanism.client.render.tileentity.RenderIndustrialAlarm.AlarmRenderState;
import mekanism.client.render.tileentity.RenderNutritionalLiquifier;
import mekanism.client.render.tileentity.RenderNutritionalLiquifier.LiquifierRenderState;
import mekanism.client.render.tileentity.RenderPersonalChest;
import mekanism.client.render.tileentity.RenderPigmentMixer;
import mekanism.client.render.tileentity.RenderPigmentMixer.PigmentMixerRenderState;
import mekanism.client.render.tileentity.RenderSPS;
import mekanism.client.render.tileentity.RenderSPS.SPSRenderState;
import mekanism.client.render.tileentity.RenderSeismicVibrator;
import mekanism.client.render.tileentity.RenderSeismicVibrator.VibratorRenderState;
import mekanism.client.render.tileentity.RenderTeleporter;
import mekanism.client.render.tileentity.RenderTeleporter.TeleporterRenderState;
import mekanism.client.render.tileentity.RenderThermalEvaporationPlant;
import mekanism.client.render.tileentity.RenderThermalEvaporationPlant.TEPRenderState;
import mekanism.client.render.tileentity.RenderThermoelectricBoiler;
import mekanism.client.render.tileentity.RenderThermoelectricBoiler.BoilerRenderState;
import mekanism.client.render.transmitter.RenderLogisticalTransporter;
import mekanism.client.render.transmitter.RenderMechanicalPipe;
import mekanism.client.render.transmitter.RenderPressurizedTube;
import mekanism.client.render.transmitter.RenderThermodynamicConductor;
import mekanism.client.render.transmitter.RenderUniversalCable;
import mekanism.client.render.transmitter.TransmitterRenderState;
import mekanism.client.render.transmitter.TransmitterRenderState.PipeRenderState;
import mekanism.client.render.transmitter.TransmitterRenderState.TransporterRenderState;
import mekanism.common.Mekanism;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registries.MekanismTileEntityTypes;
import mekanism.common.tile.TileEntityBin;
import mekanism.common.tile.TileEntityEnergyCube;
import mekanism.common.tile.TileEntityFluidTank;
import mekanism.common.tile.TileEntityIndustrialAlarm;
import mekanism.common.tile.TileEntityPersonalChest;
import mekanism.common.tile.TileEntityTeleporter;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.machine.TileEntityDimensionalStabilizer;
import mekanism.common.tile.machine.TileEntityNutritionalLiquifier;
import mekanism.common.tile.machine.TileEntityPigmentMixer;
import mekanism.common.tile.machine.TileEntitySeismicVibrator;
import mekanism.common.tile.multiblock.TileEntityBoilerCasing;
import mekanism.common.tile.multiblock.TileEntityDynamicTank;
import mekanism.common.tile.multiblock.TileEntitySPSCasing;
import mekanism.common.tile.multiblock.TileEntityThermalEvaporationController;
import mekanism.common.tile.transmitter.TileEntityLogisticalTransporterBase;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityPressurizedTube;
import mekanism.common.tile.transmitter.TileEntityThermodynamicConductor;
import mekanism.common.tile.transmitter.TileEntityUniversalCable;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;

public class MekanismBlockEntityRenderers {

    private MekanismBlockEntityRenderers() {
    }

    public static final BlockEntityRendererDeferredRegister RENDERERS = new BlockEntityRendererDeferredRegister(Mekanism.MODID);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityDigitalMiner, DigitalMinerRenderState>> DIGITAL_MINER = RENDERERS.registerSimple(MekanismTileEntityTypes.DIGITAL_MINER, RenderDigitalMiner::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityDimensionalStabilizer, StabilizerRenderState>> DIMENSIONAL_STABILIZER = RENDERERS.registerSimple(MekanismTileEntityTypes.DIMENSIONAL_STABILIZER, RenderDimensionalStabilizer::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPersonalChest, ChestRenderState>> PERSONAL_CHEST = RENDERERS.register(MekanismTileEntityTypes.PERSONAL_CHEST, RenderPersonalChest::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityNutritionalLiquifier, LiquifierRenderState>> NUTRITIONAL_LIQUIFIER = RENDERERS.register(MekanismTileEntityTypes.NUTRITIONAL_LIQUIFIER, RenderNutritionalLiquifier::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPigmentMixer, PigmentMixerRenderState>> PIGMENT_MIXER = RENDERERS.registerSimple(MekanismTileEntityTypes.PIGMENT_MIXER, RenderPigmentMixer::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntitySeismicVibrator, VibratorRenderState>> SEISMIC_VIBRATOR = RENDERERS.registerSimple(MekanismTileEntityTypes.SEISMIC_VIBRATOR, RenderSeismicVibrator::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityTeleporter, TeleporterRenderState>> TELEPORTER = RENDERERS.registerSimple(MekanismTileEntityTypes.TELEPORTER, RenderTeleporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermalEvaporationController, TEPRenderState>> THERMAL_EVAPORATION_CONTROLLER = RENDERERS.registerSimple(MekanismTileEntityTypes.THERMAL_EVAPORATION_CONTROLLER, RenderThermalEvaporationPlant::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityIndustrialAlarm, AlarmRenderState>> INDUSTRIAL_ALARM = RENDERERS.registerSimple(MekanismTileEntityTypes.INDUSTRIAL_ALARM, RenderIndustrialAlarm::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBoilerCasing, BoilerRenderState>> BOILER_CASING = RENDERERS.registerSimple(MekanismTileEntityTypes.BOILER_CASING, RenderThermoelectricBoiler::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBoilerCasing, BoilerRenderState>> BOILER_VALVE = RENDERERS.registerSimple(MekanismTileEntityTypes.BOILER_VALVE, RenderThermoelectricBoiler::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityDynamicTank, DynamicTankRenderState>> DYNAMIC_TANK = RENDERERS.registerSimple(MekanismTileEntityTypes.DYNAMIC_TANK, RenderDynamicTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityDynamicTank, DynamicTankRenderState>> DYNAMIC_VALVE = RENDERERS.registerSimple(MekanismTileEntityTypes.DYNAMIC_VALVE, RenderDynamicTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntitySPSCasing, SPSRenderState>> SPS_CASING = RENDERERS.registerSimple(MekanismTileEntityTypes.SPS_CASING, RenderSPS::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntitySPSCasing, SPSRenderState>> SPS_PORT = RENDERERS.registerSimple(MekanismTileEntityTypes.SPS_PORT, RenderSPS::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBin, BinRenderState>> BASIC_BIN = RENDERERS.register(MekanismTileEntityTypes.BASIC_BIN, RenderBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBin, BinRenderState>> ADVANCED_BIN = RENDERERS.register(MekanismTileEntityTypes.ADVANCED_BIN, RenderBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBin, BinRenderState>> ELITE_BIN = RENDERERS.register(MekanismTileEntityTypes.ELITE_BIN, RenderBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBin, BinRenderState>> ULTIMATE_BIN = RENDERERS.register(MekanismTileEntityTypes.ULTIMATE_BIN, RenderBin::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBin, BinRenderState>> CREATIVE_BIN = RENDERERS.register(MekanismTileEntityTypes.CREATIVE_BIN, RenderBin::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityEnergyCube, EnergyCubeRenderState>> BASIC_ENERGY_CUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.BASIC_ENERGY_CUBE, RenderEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityEnergyCube, EnergyCubeRenderState>> ADVANCED_ENERGY_CUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.ADVANCED_ENERGY_CUBE, RenderEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityEnergyCube, EnergyCubeRenderState>> ELITE_ENERGY_CUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.ELITE_ENERGY_CUBE, RenderEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityEnergyCube, EnergyCubeRenderState>> ULTIMATE_ENERGY_CUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.ULTIMATE_ENERGY_CUBE, RenderEnergyCube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityEnergyCube, EnergyCubeRenderState>> CREATIVE_ENERGY_CUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.CREATIVE_ENERGY_CUBE, RenderEnergyCube::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFluidTank, FluidTankRenderState>> BASIC_FLUID_TANK = RENDERERS.registerSimple(MekanismTileEntityTypes.BASIC_FLUID_TANK, RenderFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFluidTank, FluidTankRenderState>> ADVANCED_FLUID_TANK = RENDERERS.registerSimple(MekanismTileEntityTypes.ADVANCED_FLUID_TANK, RenderFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFluidTank, FluidTankRenderState>> ELITE_FLUID_TANK = RENDERERS.registerSimple(MekanismTileEntityTypes.ELITE_FLUID_TANK, RenderFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFluidTank, FluidTankRenderState>> ULTIMATE_FLUID_TANK = RENDERERS.registerSimple(MekanismTileEntityTypes.ULTIMATE_FLUID_TANK, RenderFluidTank::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFluidTank, FluidTankRenderState>> CREATIVE_FLUID_TANK = RENDERERS.registerSimple(MekanismTileEntityTypes.CREATIVE_FLUID_TANK, RenderFluidTank::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> BASIC_LOGISTICAL_TRANSPORTER = RENDERERS.register(MekanismTileEntityTypes.BASIC_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> ADVANCED_LOGISTICAL_TRANSPORTER = RENDERERS.register(MekanismTileEntityTypes.ADVANCED_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> ELITE_LOGISTICAL_TRANSPORTER = RENDERERS.register(MekanismTileEntityTypes.ELITE_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> ULTIMATE_LOGISTICAL_TRANSPORTER = RENDERERS.register(MekanismTileEntityTypes.ULTIMATE_LOGISTICAL_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> RESTRICTIVE_TRANSPORTER = RENDERERS.register(MekanismTileEntityTypes.RESTRICTIVE_TRANSPORTER, RenderLogisticalTransporter::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityLogisticalTransporterBase, TransporterRenderState>> DIVERSION_TRANSPORTER = RENDERERS.register(MekanismTileEntityTypes.DIVERSION_TRANSPORTER, RenderLogisticalTransporter::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> BASIC_MECHANICAL_PIPE = RENDERERS.registerSimple(MekanismTileEntityTypes.BASIC_MECHANICAL_PIPE, RenderMechanicalPipe::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> ADVANCED_MECHANICAL_PIPE = RENDERERS.registerSimple(MekanismTileEntityTypes.ADVANCED_MECHANICAL_PIPE, RenderMechanicalPipe::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> ELITE_MECHANICAL_PIPE = RENDERERS.registerSimple(MekanismTileEntityTypes.ELITE_MECHANICAL_PIPE, RenderMechanicalPipe::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityMechanicalPipe, PipeRenderState>> ULTIMATE_MECHANICAL_PIPE = RENDERERS.registerSimple(MekanismTileEntityTypes.ULTIMATE_MECHANICAL_PIPE, RenderMechanicalPipe::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> BASIC_PRESSURIZED_TUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.BASIC_PRESSURIZED_TUBE, RenderPressurizedTube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> ADVANCED_PRESSURIZED_TUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.ADVANCED_PRESSURIZED_TUBE, RenderPressurizedTube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> ELITE_PRESSURIZED_TUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.ELITE_PRESSURIZED_TUBE, RenderPressurizedTube::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityPressurizedTube, TransmitterRenderState>> ULTIMATE_PRESSURIZED_TUBE = RENDERERS.registerSimple(MekanismTileEntityTypes.ULTIMATE_PRESSURIZED_TUBE, RenderPressurizedTube::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> BASIC_UNIVERSAL_CABLE = RENDERERS.registerSimple(MekanismTileEntityTypes.BASIC_UNIVERSAL_CABLE, RenderUniversalCable::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> ADVANCED_UNIVERSAL_CABLE = RENDERERS.registerSimple(MekanismTileEntityTypes.ADVANCED_UNIVERSAL_CABLE, RenderUniversalCable::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> ELITE_UNIVERSAL_CABLE = RENDERERS.registerSimple(MekanismTileEntityTypes.ELITE_UNIVERSAL_CABLE, RenderUniversalCable::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityUniversalCable, TransmitterRenderState>> ULTIMATE_UNIVERSAL_CABLE = RENDERERS.registerSimple(MekanismTileEntityTypes.ULTIMATE_UNIVERSAL_CABLE, RenderUniversalCable::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> BASIC_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(MekanismTileEntityTypes.BASIC_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> ADVANCED_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(MekanismTileEntityTypes.ADVANCED_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> ELITE_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(MekanismTileEntityTypes.ELITE_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityThermodynamicConductor, TransmitterRenderState>> ULTIMATE_THERMODYNAMIC_CONDUCTOR = RENDERERS.registerSimple(MekanismTileEntityTypes.ULTIMATE_THERMODYNAMIC_CONDUCTOR, RenderThermodynamicConductor::new);
}