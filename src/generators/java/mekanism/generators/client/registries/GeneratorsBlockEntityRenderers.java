package mekanism.generators.client.registries;

import mekanism.client.registration.BlockEntityRendererDeferredRegister;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.generators.client.render.RenderBioGenerator;
import mekanism.generators.client.render.RenderBioGenerator.BioGeneratorRenderState;
import mekanism.generators.client.render.RenderFissionReactor;
import mekanism.generators.client.render.RenderFissionReactor.FissionRenderState;
import mekanism.generators.client.render.RenderFusionReactor;
import mekanism.generators.client.render.RenderFusionReactor.FusionRenderState;
import mekanism.generators.client.render.RenderIndustrialTurbine;
import mekanism.generators.client.render.RenderIndustrialTurbine.TurbineRenderState;
import mekanism.generators.client.render.RenderTurbineRotor;
import mekanism.generators.client.render.RenderTurbineRotor.TurbineRotorRenderState;
import mekanism.generators.client.render.RenderWindGenerator;
import mekanism.generators.client.render.RenderWindGenerator.WindGeneratorRenderState;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.registries.GeneratorsTileEntityTypes;
import mekanism.generators.common.tile.TileEntityBioGenerator;
import mekanism.generators.common.tile.TileEntityWindGenerator;
import mekanism.generators.common.tile.fission.TileEntityFissionReactorCasing;
import mekanism.generators.common.tile.fusion.TileEntityFusionReactorController;
import mekanism.generators.common.tile.turbine.TileEntityTurbineCasing;
import mekanism.generators.common.tile.turbine.TileEntityTurbineRotor;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class GeneratorsBlockEntityRenderers {

    private GeneratorsBlockEntityRenderers() {
    }

    public static final BlockEntityRendererDeferredRegister RENDERERS = new BlockEntityRendererDeferredRegister(MekanismGenerators.MODID);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityBioGenerator, BioGeneratorRenderState>> BIO_GENERATOR =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.BIO_GENERATOR, RenderBioGenerator::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityWindGenerator, WindGeneratorRenderState>> WIND_GENERATOR =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.WIND_GENERATOR, RenderWindGenerator::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFusionReactorController, FusionRenderState>> FUSION_REACTOR_CONTROLLER =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.FUSION_REACTOR_CONTROLLER, RenderFusionReactor::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFissionReactorCasing, FissionRenderState>> FISSION_REACTOR_CASING =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.FISSION_REACTOR_CASING, RenderFissionReactor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFissionReactorCasing, FissionRenderState>> FISSION_REACTOR_PORT =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.FISSION_REACTOR_PORT, RenderFissionReactor::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityFissionReactorCasing, FissionRenderState>> FISSION_REACTOR_LOGIC_ADAPTER =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.FISSION_REACTOR_LOGIC_ADAPTER, RenderFissionReactor::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityTurbineRotor, TurbineRotorRenderState>> TURBINE_ROTOR =
          RENDERERS.register(GeneratorsTileEntityTypes.TURBINE_ROTOR, RenderTurbineRotor::new);

    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityTurbineCasing, TurbineRenderState>> TURBINE_CASING =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.TURBINE_CASING, RenderIndustrialTurbine::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityTurbineCasing, TurbineRenderState>> TURBINE_VALVE =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.TURBINE_VALVE, RenderIndustrialTurbine::new);
    public static final MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TileEntityTurbineCasing, TurbineRenderState>> TURBINE_VENT =
          RENDERERS.registerSimple(GeneratorsTileEntityTypes.TURBINE_VENT, RenderIndustrialTurbine::new);
}