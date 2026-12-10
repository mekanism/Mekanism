package mekanism.client;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import mekanism.client.render.RenderPropertiesProvider;
import mekanism.common.block.BlockMekanism;
import mekanism.common.block.interfaces.IColoredBlock;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidRegistryObject;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public class ClientRegistrationUtil {

    private static final Identifier FLUID_OVERLAY = Identifier.withDefaultNamespace("block/water_overlay");
    private static final Identifier FLUID_RENDER_OVERLAY = Identifier.withDefaultNamespace("textures/misc/underwater.png");

    private static final List<BlockTintSource> COLORED_BLOCK_COLOR = Collections.singletonList(state -> {
        Block block = state.getBlock();
        if (block instanceof IColoredBlock coloredBlock) {
            return coloredBlock.getColor().getPackedColor();
        }
        return CommonColors.WHITE;
    });

    private ClientRegistrationUtil() {
    }

    @SafeVarargs
    public static void registerBlockColorHandler(RegisterColorHandlersEvent.BlockTintSources event, BlockTintSource tintSource, Holder<Block>... blocks) {
        event.register(Collections.singletonList(tintSource), Arrays.stream(blocks).map(Holder::value).toArray(Block[]::new));
    }

    public static void registerIColoredBlockHandler(RegisterColorHandlersEvent event, BlockRegistryObject<?, ?>... blocks) {
        //TODO - 26.3: Should we move plastic blocks to a custom model that handles the tinting?
        if (event instanceof RegisterColorHandlersEvent.BlockTintSources blockEvent) {
            blockEvent.register(COLORED_BLOCK_COLOR, Arrays.stream(blocks).map(Holder::value).toArray(Block[]::new));
        }
    }

    public static void registerDecorators(RegisterItemDecorationsEvent event, IItemDecorator decorator, ItemLike... items) {
        for (ItemLike item : items) {
            event.register(item, decorator);
        }
    }

    public static void registerBlockExtensions(RegisterClientExtensionsEvent event, BlockDeferredRegister allBlocks) {
        for (Holder<Block> primaryEntry : allBlocks.getPrimaryEntries()) {
            if (primaryEntry.value() instanceof BlockMekanism) {
                event.registerBlock(RenderPropertiesProvider.PARTICLE_HANDLER, primaryEntry);
            }
        }
    }

    public static void registerFluidExtensions(RegisterClientExtensionsEvent event, FluidDeferredRegister allFluids) {
        for (FluidRegistryObject<?, ?, ?> registryObject : allFluids.getEntries()) {
            float red = ARGB.redFloat(registryObject.color());
            float green = ARGB.greenFloat(registryObject.color());
            float blue = ARGB.blueFloat(registryObject.color());
            event.registerFluid(new IClientFluidExtensions() {
                @Override
                public Identifier getRenderOverlayTexture(Minecraft mc) {
                    return FLUID_RENDER_OVERLAY;
                }

                @Override
                public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
                    //Note: Similarly to vanilla we don't bother applying a different value for alpha
                    fluidFogColor.set(red, green, blue);
                }

                @Override
                public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fog) {
                    //Copy of logic for water except always treating it as if it was a player who has no water vision
                    // and does not take the biome's closer water fog into account
                    fog.environmentalStart = camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_START_DISTANCE, partialTick);
                    fog.environmentalEnd = camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_END_DISTANCE, partialTick);

                    fog.skyEnd = fog.environmentalEnd;
                    fog.cloudEnd = fog.environmentalEnd;
                }
            }, registryObject);
        }
    }

    public static void registerFluidModels(RegisterFluidModelsEvent event, FluidDeferredRegister fluidDeferredRegister) {
        for (FluidRegistryObject<?, ?, ?> registryObject : fluidDeferredRegister.getEntries()) {
            event.register(registryObject, new FluidModel.Unbaked(
                  new Material(registryObject.stillTexture()),
                  new Material(registryObject.flowingTexture()),
                  //For now all our fluids use the same "overlay" for being against glass as vanilla water.
                  new Material(FLUID_OVERLAY),
                  FluidTintSources.constant(registryObject.color())
            ));
        }
    }
}