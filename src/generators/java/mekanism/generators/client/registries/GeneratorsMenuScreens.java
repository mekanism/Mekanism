package mekanism.generators.client.registries;

import mekanism.client.registration.MenuScreenDeferredRegister;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import mekanism.generators.client.gui.GuiBioGenerator;
import mekanism.generators.client.gui.GuiFissionReactor;
import mekanism.generators.client.gui.GuiFissionReactorLogicAdapter;
import mekanism.generators.client.gui.GuiFissionReactorStats;
import mekanism.generators.client.gui.GuiFusionReactorController;
import mekanism.generators.client.gui.GuiFusionReactorFuel;
import mekanism.generators.client.gui.GuiFusionReactorHeat;
import mekanism.generators.client.gui.GuiFusionReactorLogicAdapter;
import mekanism.generators.client.gui.GuiFusionReactorStats;
import mekanism.generators.client.gui.GuiGasGenerator;
import mekanism.generators.client.gui.GuiHeatGenerator;
import mekanism.generators.client.gui.GuiIndustrialTurbine;
import mekanism.generators.client.gui.GuiSolarGenerator;
import mekanism.generators.client.gui.GuiTurbineStats;
import mekanism.generators.client.gui.GuiWindGenerator;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.registries.GeneratorsContainerTypes;
import mekanism.generators.common.tile.TileEntityAdvancedSolarGenerator;
import mekanism.generators.common.tile.TileEntityBioGenerator;
import mekanism.generators.common.tile.TileEntityGasGenerator;
import mekanism.generators.common.tile.TileEntityHeatGenerator;
import mekanism.generators.common.tile.TileEntitySolarGenerator;
import mekanism.generators.common.tile.TileEntityWindGenerator;
import mekanism.generators.common.tile.fission.TileEntityFissionReactorCasing;
import mekanism.generators.common.tile.fission.TileEntityFissionReactorLogicAdapter;
import mekanism.generators.common.tile.fusion.TileEntityFusionReactorController;
import mekanism.generators.common.tile.fusion.TileEntityFusionReactorLogicAdapter;
import mekanism.generators.common.tile.turbine.TileEntityTurbineCasing;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;

public class GeneratorsMenuScreens {

    private GeneratorsMenuScreens() {
    }

    public static final MenuScreenDeferredRegister SCREENS = new MenuScreenDeferredRegister(MekanismGenerators.MODID);

    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityBioGenerator>, GuiBioGenerator>> BIO_GENERATOR =
          SCREENS.register(GeneratorsContainerTypes.BIO_GENERATOR, GuiBioGenerator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityGasGenerator>, GuiGasGenerator>> GAS_BURNING_GENERATOR =
          SCREENS.register(GeneratorsContainerTypes.GAS_BURNING_GENERATOR, GuiGasGenerator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityHeatGenerator>, GuiHeatGenerator>> HEAT_GENERATOR =
          SCREENS.register(GeneratorsContainerTypes.HEAT_GENERATOR, GuiHeatGenerator::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityTurbineCasing>, GuiIndustrialTurbine>> INDUSTRIAL_TURBINE =
          SCREENS.register(GeneratorsContainerTypes.INDUSTRIAL_TURBINE, GuiIndustrialTurbine::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityFissionReactorCasing>, GuiFissionReactor>> FISSION_REACTOR =
          SCREENS.register(GeneratorsContainerTypes.FISSION_REACTOR, GuiFissionReactor::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityFissionReactorCasing>, GuiFissionReactorStats>> FISSION_REACTOR_STATS =
          SCREENS.register(GeneratorsContainerTypes.FISSION_REACTOR_STATS, GuiFissionReactorStats::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityFissionReactorLogicAdapter>, GuiFissionReactorLogicAdapter>> FISSION_REACTOR_LOGIC_ADAPTER =
          SCREENS.register(GeneratorsContainerTypes.FISSION_REACTOR_LOGIC_ADAPTER, GuiFissionReactorLogicAdapter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityFusionReactorController>, GuiFusionReactorController>> FUSION_REACTOR_CONTROLLER =
          SCREENS.register(GeneratorsContainerTypes.FUSION_REACTOR_CONTROLLER, GuiFusionReactorController::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityFusionReactorController>, GuiFusionReactorFuel>> FUSION_REACTOR_FUEL =
          SCREENS.register(GeneratorsContainerTypes.FUSION_REACTOR_FUEL, GuiFusionReactorFuel::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityFusionReactorController>, GuiFusionReactorHeat>> FUSION_REACTOR_HEAT =
          SCREENS.register(GeneratorsContainerTypes.FUSION_REACTOR_HEAT, GuiFusionReactorHeat::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityFusionReactorLogicAdapter>, GuiFusionReactorLogicAdapter>> FUSION_REACTOR_LOGIC_ADAPTER =
          SCREENS.register(GeneratorsContainerTypes.FUSION_REACTOR_LOGIC_ADAPTER, GuiFusionReactorLogicAdapter::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityFusionReactorController>, GuiFusionReactorStats>> FUSION_REACTOR_STATS =
          SCREENS.register(GeneratorsContainerTypes.FUSION_REACTOR_STATS, GuiFusionReactorStats::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntitySolarGenerator>, GuiSolarGenerator<TileEntitySolarGenerator>>> SOLAR_GENERATOR =
          registerSolar(GeneratorsContainerTypes.SOLAR_GENERATOR);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityAdvancedSolarGenerator>, GuiSolarGenerator<TileEntityAdvancedSolarGenerator>>> ADVANCED_SOLAR_GENERATOR =
          registerSolar(GeneratorsContainerTypes.ADVANCED_SOLAR_GENERATOR);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<EmptyTileContainer<TileEntityTurbineCasing>, GuiTurbineStats>> TURBINE_STATS =
          SCREENS.register(GeneratorsContainerTypes.TURBINE_STATS, GuiTurbineStats::new);
    public static final MekanismDeferredHolder<ScreenConstructor<?, ?>, ScreenConstructor<MekanismTileContainer<TileEntityWindGenerator>, GuiWindGenerator>> WIND_GENERATOR =
          SCREENS.register(GeneratorsContainerTypes.WIND_GENERATOR, GuiWindGenerator::new);

    @SuppressWarnings("RedundantTypeArguments")
    private static <TILE extends TileEntitySolarGenerator> MekanismDeferredHolder<MenuScreens.ScreenConstructor<?, ?>,
          MenuScreens.ScreenConstructor<MekanismTileContainer<TILE>, GuiSolarGenerator<TILE>>> registerSolar(ContainerTypeRegistryObject<MekanismTileContainer<TILE>> holder) {
        return SCREENS.<MekanismTileContainer<TILE>, GuiSolarGenerator<TILE>>registerMulti(holder, GuiSolarGenerator::new);
    }
}