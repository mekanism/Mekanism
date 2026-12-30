package mekanism.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.UUID;
import mekanism.api.MekanismClientRegistries;
import mekanism.client.model.MekaSuitModuleModelCallback;
import mekanism.client.model.robit.RobitSkinManager;
import mekanism.client.recipe_viewer.RVTransferUtils;
import mekanism.client.registries.MekanismBlockEntityRenderers;
import mekanism.client.registries.MekanismBlockStateModels;
import mekanism.client.registries.MekanismConditionalItemModelPropertyTypes;
import mekanism.client.registries.MekanismEntityRenderers;
import mekanism.client.registries.MekanismItemModelTypes;
import mekanism.client.registries.MekanismItemTintSourceTypes;
import mekanism.client.registries.MekanismMekaSuitModuleModels;
import mekanism.client.registries.MekanismMenuScreens;
import mekanism.client.registries.MekanismModelLoaders;
import mekanism.client.registries.MekanismParticleProviders;
import mekanism.client.registries.MekanismSelectItemModelPropertyTypes;
import mekanism.client.registries.MekanismSpecialModelRendererTypes;
import mekanism.client.render.RenderTickHandler;
import mekanism.client.render.tileentity.RenderSPS;
import mekanism.client.render.transmitter.TransmitterContentsManager;
import mekanism.client.sound.SoundHandler;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.base.IModModule;
import mekanism.common.lib.radiation.ClientRadiation;
import mekanism.common.lib.security.SecurityData;
import mekanism.common.lib.transmitter.TransmitterNetworkRegistry;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketKey;
import mekanism.common.recipe.MekanismRecipeType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo;
import net.neoforged.neoforge.client.registries.ModifyClientRegistriesEvent;
import net.neoforged.neoforge.client.registries.NewClientRegistryEvent;
import org.jspecify.annotations.Nullable;

@Mod(value = Mekanism.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Mekanism.MODID, value = Dist.CLIENT)
public class MekanismClient {

    public static final Map<UUID, SecurityData> clientSecurityMap = new Object2ObjectOpenHashMap<>();
    public static final Map<UUID, String> clientUUIDMap = new Object2ObjectOpenHashMap<>();
    private static boolean isConnected;
    private static RecipeMap clientRecipeMap = RecipeMap.EMPTY;

    public MekanismClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        container.<ModDisplayInfo>registerExtensionPoint(ModDisplayInfo.class, () -> new MekanismModDisplayInfo(container, MekanismLang.MEKANISM));
        modEventBus.register(TransmitterContentsManager.class);
        modEventBus.register(RobitSpriteUploader.class);
        modEventBus.register(RobitSkinManager.class);
        modEventBus.addListener(NewClientRegistryEvent.class, this::registerRegistries);
        modEventBus.addListener(ModifyClientRegistriesEvent.class, this::modifyRegistries);
        MekanismBlockEntityRenderers.RENDERERS.register(modEventBus);
        MekanismBlockStateModels.MODELS.register(modEventBus);
        MekanismConditionalItemModelPropertyTypes.PROPERTY_TYPES.register(modEventBus);
        MekanismEntityRenderers.RENDERERS.register(modEventBus);
        MekanismItemModelTypes.MODEL_TYPES.register(modEventBus);
        MekanismItemTintSourceTypes.TINT_SOURCE_TYPES.register(modEventBus);
        MekanismMekaSuitModuleModels.MODELS.register(modEventBus);
        MekanismMenuScreens.SCREENS.register(modEventBus);
        MekanismModelLoaders.LOADERS.register(modEventBus);
        MekanismParticleProviders.PROVIDERS.register(modEventBus);
        MekanismSelectItemModelPropertyTypes.PROPERTY_TYPES.register(modEventBus);
        MekanismSpecialModelRendererTypes.RENDERER_TYPES.register(modEventBus);
    }

    public static void updateKey(KeyMapping key, int type) {
        updateKey(key.isDown(), type);
    }

    public static void updateKey(boolean pressed, int type) {
        if (Minecraft.getInstance().player != null) {
            UUID playerUUID = Minecraft.getInstance().player.getUUID();
            boolean down = Minecraft.getInstance().gui.screen() == null && pressed;
            if (down != Mekanism.keyMap.has(playerUUID, type)) {
                PacketUtils.sendToServer(new PacketKey(type, down));
                Mekanism.keyMap.update(playerUUID, type, down);
            }
        }
    }

    private void registerRegistries(NewClientRegistryEvent event) {
        event.register(MekanismClientRegistries.MEKA_SUIT_MODULE_MODEL);
    }

    private void modifyRegistries(ModifyClientRegistriesEvent event) {
        event.getRegistry(MekanismClientRegistries.Keys.MEKA_SUIT_MODULE_MODEL).addCallback(MekaSuitModuleModelCallback.INSTANCE);
    }

    /// Reset things that aren't needed between levels or would leak
    public static void resetDimensionChange() {
        Mekanism.playerState.clear(true);
        Mekanism.activeVibrators.clear();
        ClientRadiation.resetClient();
        RenderSPS.clearBoltRenderers();
        TransmitterNetworkRegistry.clearClientNetworks();
        RenderTickHandler.clearQueued();

        for (IModModule module : Mekanism.modulesLoaded) {
            module.resetClientDimensionChanged();
        }
    }

    public static void reset() {
        clientSecurityMap.clear();
        clientUUIDMap.clear();
        clientRecipeMap = RecipeMap.EMPTY;
        RVTransferUtils.clearPendingTransfers();

        ClientTickHandler.reset();
        SoundHandler.radiationSoundMap.clear();
        MekanismRecipeType.clearCache();

        resetDimensionChange();

        for (IModModule module : Mekanism.modulesLoaded) {
            module.resetClient();
        }
    }

    public static void launchClient(Connection connection) {
        for (IModModule module : Mekanism.modulesLoaded) {
            module.launchClient(connection);
        }
    }

    @Nullable
    public static Level tryGetClientWorld() {
        return Minecraft.getInstance().level;
    }

    @Nullable
    public static Player tryGetClientPlayer() {
        return Minecraft.getInstance().player;
    }

    public static boolean tryGetAdvancedTooltips() {
        return Minecraft.getInstance().options.advancedItemTooltips;
    }

    @SubscribeEvent
    public static void onCloneRespawn(ClientPlayerNetworkEvent.Clone event) {
        if (event.getOldPlayer().level() != event.getNewPlayer().level()) {
            resetDimensionChange();
        }
    }

    @SubscribeEvent
    public static void onJoinServer(ClientPlayerNetworkEvent.LoggingIn event) {
        if (!isConnected) {//Note: This should always be true when the event is fired
            isConnected = true;
            launchClient(event.getConnection());
        }
    }

    @SubscribeEvent
    public static void onLeaveServer(ClientPlayerNetworkEvent.LoggingOut event) {
        //Note: We check if the client has actually connected before handling this, as this event is also called when the client is setting up the server
        if (isConnected) {
            isConnected = false;
            reset();
        }
    }

    @SubscribeEvent
    public static void recipesUpdated(RecipesReceivedEvent event) {
        //Note: Dedicated servers first connection the server sends recipes then tags, and on reload sends tags then recipes.
        // We ignore this fact and only clear the cache in the recipes updated event however, as the cache should already be
        // empty on our initial connection, and even if it isn't the client has no way to query the recipes and cause the
        // caches to be initialized before the tags are then received as we lazily initialize our recipe caches.
        MekanismRecipeType.clearCache();
        clientRecipeMap = event.getRecipeMap();
    }

    public static RecipeMap clientRecipes() {
        return clientRecipeMap;
    }
}