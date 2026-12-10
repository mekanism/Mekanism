package mekanism.client;

import com.google.common.reflect.TypeToken;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.gear.IClientModuleHelper;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.recipes.book.MekanismBookCategory;
import mekanism.api.recipes.ingredients.chemical.display.ChemicalStackContentsFactory;
import mekanism.api.tier.BaseTier;
import mekanism.client.key.MekanismKeyHandler;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.particle.LaserParticleGroup;
import mekanism.client.pip.CompassPiP;
import mekanism.client.pip.RobitSkinPreviewPiP;
import mekanism.client.render.RenderPropertiesProvider;
import mekanism.client.render.RenderPropertiesProvider.MekCustomArmorRenderProperties;
import mekanism.client.render.RenderTickHandler;
import mekanism.client.render.armor.ChestArmor;
import mekanism.client.render.armor.FreeRunnerArmor;
import mekanism.client.render.armor.MekaSuitArmor;
import mekanism.client.render.entity.FlameModel;
import mekanism.client.render.hud.MekaSuitEnergyLevel;
import mekanism.client.render.hud.MekanismHUD;
import mekanism.client.render.hud.MekanismStatusOverlay;
import mekanism.client.render.hud.RadiationOverlay;
import mekanism.client.render.item.GenericBarDecorator;
import mekanism.client.render.item.MekaSuitBarDecorator;
import mekanism.client.render.item.TransmitterTypeDecorator;
import mekanism.client.render.layer.MekanismArmorLayer;
import mekanism.client.render.lib.effect.BillboardingEffectFeatureRenderer;
import mekanism.client.render.lib.effect.BoltFeatureRenderer;
import mekanism.client.render.lib.effect.LaserFeatureRenderer;
import mekanism.client.render.outline.MekanismOutlineFeatureRender;
import mekanism.client.render.tileentity.RenderPigmentMixer;
import mekanism.client.render.tileentity.RenderSeismicVibrator;
import mekanism.client.sound.SoundHandler;
import mekanism.common.Mekanism;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.item.gear.ItemJetpack;
import mekanism.common.item.gear.ItemMekaSuitArmor;
import mekanism.common.item.gear.ItemScubaTank;
import mekanism.common.registration.impl.RecipeBookCategoryDeferredRegister.MekanismRecipeBookTypes;
import mekanism.common.registries.MekanismAttachmentTypes;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.registries.MekanismItems;
import mekanism.common.registries.MekanismModules;
import mekanism.common.registries.MekanismRecipeBookCategories;
import mekanism.common.resource.BlockResourceInfo;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.tile.qio.QIOBlockTintSource;
import mekanism.common.tile.transmitter.LogisticalTransporterBlockTintSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.object.armorstand.ArmorStandModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFeatureRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.recipebook.RecipeDisplayResultIdExtractor;
import net.neoforged.neoforge.client.recipebook.RecipeDisplayResultTooltipExtractor;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(modid = Mekanism.MODID, value = Dist.CLIENT)
public class ClientRegistration {

    @SubscribeEvent
    public static void init(FMLClientSetupEvent event) {
        NeoForge.EVENT_BUS.register(new ClientTickHandler());
        NeoForge.EVENT_BUS.register(new RenderTickHandler());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PlaySoundEvent.class, SoundHandler::onTilePlaySound);
        IClientModuleHelper moduleHelper = IClientModuleHelper.INSTANCE;
        moduleHelper.addMekaSuitModuleModels(Mekanism.rl("entity/mekasuit_modules"));
        moduleHelper.addMekaSuitModuleModelSpec("jetpack", MekanismModules.JETPACK_UNIT, EquipmentSlot.CHEST);
        moduleHelper.addMekaSuitModuleModelSpec("modulator", MekanismModules.GRAVITATIONAL_MODULATING_UNIT, EquipmentSlot.CHEST);
        moduleHelper.addMekaSuitModuleModelSpec("elytra", MekanismModules.ELYTRA_UNIT, EquipmentSlot.CHEST, state -> state.isFallFlying);
    }

    @SubscribeEvent
    public static void registerFeatures(RegisterFeatureRenderersEvent event) {
        event.register(BillboardingEffectFeatureRenderer.TYPE, new BillboardingEffectFeatureRenderer());
        event.register(BoltFeatureRenderer.TYPE, new BoltFeatureRenderer());
        event.register(LaserFeatureRenderer.TYPE, new LaserFeatureRenderer());
        event.register(MekanismOutlineFeatureRender.TYPE, new MekanismOutlineFeatureRender());
    }

    @SubscribeEvent
    public static void registerParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(LaserParticleGroup.TYPE, LaserParticleGroup::new);
    }

    @SubscribeEvent
    public static void registerKeybindings(RegisterKeyMappingsEvent event) {
        MekanismKeyHandler.registerKeybindings(event);
    }

    @SubscribeEvent
    public static void registerPiPs(RegisterPictureInPictureRenderersEvent event) {
        event.register(CompassPiP.State.class, CompassPiP::new);
        event.register(RobitSkinPreviewPiP.State.class, RobitSkinPreviewPiP::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterHudLayersEvent event) {
        //Note: We don't need to include our modid in the id as the active context is grabbed for making an RL inside the event
        event.registerBelowAll(Mekanism.rl("radiation_overlay"), RadiationOverlay.INSTANCE);
        event.registerAbove(VanillaHudLayers.ARMOR_LEVEL, Mekanism.rl("energy_level"), MekaSuitEnergyLevel.INSTANCE);
        //Render status overlay after item name rather than action bar (record_overlay) so that things like the sleep fade will render in front of our overlay
        event.registerAbove(VanillaHudLayers.SELECTED_ITEM_NAME, Mekanism.rl("status_overlay"), MekanismStatusOverlay.INSTANCE);
        event.registerAbove(VanillaHudLayers.SUBTITLE_OVERLAY, Mekanism.rl("hud"), MekanismHUD.INSTANCE);
    }

    @SubscribeEvent
    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<? extends LivingEntity, LivingEntityRenderState, ?>>() {
        }, (entity, renderState) -> {
            if (renderState instanceof HumanoidRenderState state) {
                renderState.setRenderData(MekaSuitArmor.UUID_CONTEXT, entity.getUUID());
                if (state.headEquipment.getItem() instanceof ItemMekaSuitArmor) {
                    //Note: Hiding head also implicitly hides the hat model part as it is a child of head
                    state.overrideModelPartVisibility(PartNames.HEAD, false);
                    if (state instanceof AvatarRenderState avatarState) {
                        avatarState.showHat = false;
                        avatarState.showExtraEars = false;
                    }
                }
                Item chest = state.chestEquipment.getItem();
                if (chest instanceof ItemMekaSuitArmor) {
                    state.overrideModelPartVisibility(PartNames.BODY, false);
                    if (state instanceof ArmorStandRenderState armorStandState) {
                        armorStandState.showArms = false;
                        state.overrideModelPartVisibility(ArmorStandModel.RIGHT_BODY_STICK, false);
                        state.overrideModelPartVisibility(ArmorStandModel.LEFT_BODY_STICK, false);
                        state.overrideModelPartVisibility(ArmorStandModel.SHOULDER_STICK, false);
                    } else {
                        //Don't adjust arms for armor stands as we already use vanilla's way to define the arms shouldn't be shown
                        state.overrideModelPartVisibility(PartNames.LEFT_ARM, false);
                        state.overrideModelPartVisibility(PartNames.RIGHT_ARM, false);
                        if (state instanceof AvatarRenderState avatarState) {
                            avatarState.showCape = false;
                            avatarState.showJacket = false;
                            avatarState.showLeftSleeve = false;
                            avatarState.showRightSleeve = false;
                        }
                    }
                    if (IModuleHelper.INSTANCE.isEnabled(state.chestEquipment, MekanismModules.ELYTRA_UNIT)) {
                        float scale = 0;
                        //Note: In theory the entity is always "fall flying" for wing rendering given our conditions
                        // for it rendering, but we validate it just in case.
                        //If the entity is not dive-bombing the ground (at which point the wings will be folded)
                        if (state.isFallFlying && state.xRot < 45) {
                            // then we check if the entity is not pointing steeply into the sky
                            double deltaY = entity.getDeltaMovement().y;
                            // if it isn't or if the entity has a lot of movement
                            if (state.xRot > -45 || deltaY > 1) {
                                // then we fully expand the wings
                                scale = 1;
                            } else if (deltaY > 0) {
                                // otherwise, if the entity is pointing steeply into the sky, and we have a small amount
                                // of movement (y movement between zero and one) then we partially expand the wings
                                scale = (float) deltaY;
                            }
                            // if we don't have any upwards momentum, and we are pointing steeply into the sky then we just fold the wings
                        }
                        if (entity instanceof Player) {
                            //If the entity is a player, then transition the wings gradually to their target position
                            float yRot = scale * MekaSuitArmor.ModelPos.EXPANDED_WING_Y_ROT;
                            float targetYRot = Mth.lerp(0.01F, entity.getData(MekanismAttachmentTypes.MEKASUIT_WING_YROT), yRot);
                            entity.setData(MekanismAttachmentTypes.MEKASUIT_WING_YROT, targetYRot);
                            scale = targetYRot / MekaSuitArmor.ModelPos.EXPANDED_WING_Y_ROT;
                        }
                        state.setRenderData(MekaSuitArmor.WING_SCALE, scale);
                    }
                } else if (chest instanceof ItemJetpack || chest instanceof ItemScubaTank) {
                    ItemStackRenderState bodyItem = new ItemStackRenderState();
                    Minecraft.getInstance().getEntityRenderDispatcher().itemModelResolver.updateForLiving(bodyItem, state.chestEquipment, ItemDisplayContext.NONE, entity);
                    state.setRenderData(ChestArmor.CHEST_CONTEXT, bodyItem);
                    if (state instanceof AvatarRenderState avatarState) {
                        //Hide the player's cape if they have a thick armor piece on that would clip with it
                        //TODO - 26.3: Look into the translations that CapeLayer does if the chest equipment has the humanoid layer type
                        // I think we can probably just add a wing layer type to the equipment assets, but then have the list of layers for it be empty?
                        avatarState.showCape = false;
                    }
                }
                if (state.legsEquipment.getItem() instanceof ItemMekaSuitArmor) {
                    state.overrideModelPartVisibility(PartNames.LEFT_LEG, false);
                    state.overrideModelPartVisibility(PartNames.RIGHT_LEG, false);
                    if (state instanceof AvatarRenderState avatarState) {
                        avatarState.showLeftPants = false;
                        avatarState.showRightPants = false;
                    }
                }
            }
        });
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FlameModel.FLAME_LAYER, FlameModel::createLayerDefinition);
    }

    @SubscribeEvent
    public static void registerRecipeBookTabs(RegisterRecipeBookSearchCategoriesEvent event) {
        for (MekanismRecipeBookTypes type : MekanismRecipeBookCategories.RECIPE_BOOK_CATEGORIES.getTypes()) {
            event.register(type, type.categories().stream().map(MekanismBookCategory::toRecipeBookCategory).toArray(RecipeBookCategory[]::new));
        }
        //Allow indexing chemical results in the recipe book
        event.registerResultIndexer(RecipeDisplayResultTooltipExtractor.forStack(ChemicalStackContentsFactory.INSTANCE, ChemicalStack::getTooltipLines),
                RecipeDisplayResultIdExtractor.forRegisteredType(ChemicalStackContentsFactory.INSTANCE));
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterStandalone event) {
        MekanismModelCache.INSTANCE.setup(event);
    }

    @SubscribeEvent
    public static void fluidModels(RegisterFluidModelsEvent event) {
        ClientRegistrationUtil.registerFluidModels(event, MekanismFluids.FLUIDS);
    }

    @SubscribeEvent
    public static void onModelBake(ModelEvent.BakingCompleted event) {
        MekanismModelCache.INSTANCE.onBake(event);
        //Reset any cached models now that the atlases are built
        RenderPigmentMixer.resetCached();
        RenderSeismicVibrator.resetCached();
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(RegisterColorHandlersEvent.BlockTintSources event) {
        ClientRegistrationUtil.registerBlockColorHandler(event, state -> {
                  BaseTier tier = Attribute.getBaseTier(state.getBlock());
                  if (tier != null) {
                      return tier.getPackedColor();
                  }
                  return CommonColors.WHITE;
              }, MekanismBlocks.BASIC_FLUID_TANK, MekanismBlocks.ADVANCED_FLUID_TANK, MekanismBlocks.ELITE_FLUID_TANK, MekanismBlocks.ULTIMATE_FLUID_TANK,
              MekanismBlocks.CREATIVE_FLUID_TANK);
        ClientRegistrationUtil.registerBlockColorHandler(event, QIOBlockTintSource.INSTANCE, MekanismBlocks.QIO_DRIVE_ARRAY, MekanismBlocks.QIO_DASHBOARD,
              MekanismBlocks.QIO_IMPORTER, MekanismBlocks.QIO_EXPORTER, MekanismBlocks.QIO_REDSTONE_ADAPTER);
        ClientRegistrationUtil.registerBlockColorHandler(event, LogisticalTransporterBlockTintSource.INSTANCE, MekanismBlocks.BASIC_LOGISTICAL_TRANSPORTER,
              MekanismBlocks.ADVANCED_LOGISTICAL_TRANSPORTER, MekanismBlocks.ELITE_LOGISTICAL_TRANSPORTER, MekanismBlocks.ULTIMATE_LOGISTICAL_TRANSPORTER);
        for (PrimaryResource primaryResource : PrimaryResource.VALUES) {
            BlockResourceInfo resourceInfo = primaryResource.getResourceBlockInfo();
            if (resourceInfo != null) {
                int tint = primaryResource.getTint();
                ClientRegistrationUtil.registerBlockColorHandler(event, _ -> tint, MekanismBlocks.PROCESSED_RESOURCE_BLOCKS.get(resourceInfo));
            }
        }
    }

    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        ClientRegistrationUtil.registerDecorators(event, MekaSuitBarDecorator.INSTANCE, MekanismItems.MEKASUIT_HELMET, MekanismItems.MEKASUIT_BODYARMOR);
        ClientRegistrationUtil.registerDecorators(event, GenericBarDecorator.builder().vertical().showChemical().build(),
              MekanismBlocks.BASIC_CHEMICAL_TANK, MekanismBlocks.ADVANCED_CHEMICAL_TANK, MekanismBlocks.ELITE_CHEMICAL_TANK, MekanismBlocks.ULTIMATE_CHEMICAL_TANK,
              MekanismBlocks.CREATIVE_CHEMICAL_TANK
        );
        ClientRegistrationUtil.registerDecorators(event, GenericBarDecorator.builder().vertical().showEnergy().build(),
              MekanismBlocks.BASIC_ENERGY_CUBE, MekanismBlocks.ADVANCED_ENERGY_CUBE, MekanismBlocks.ELITE_ENERGY_CUBE, MekanismBlocks.ULTIMATE_ENERGY_CUBE,
              MekanismBlocks.CREATIVE_ENERGY_CUBE,
              MekanismItems.ENERGY_TABLET
        );

        TransmitterTypeDecorator.registerDecorators(event, MekanismBlocks.BASIC_PRESSURIZED_TUBE, MekanismBlocks.ADVANCED_PRESSURIZED_TUBE,
              MekanismBlocks.ELITE_PRESSURIZED_TUBE, MekanismBlocks.ULTIMATE_PRESSURIZED_TUBE, MekanismBlocks.BASIC_THERMODYNAMIC_CONDUCTOR,
              MekanismBlocks.ADVANCED_THERMODYNAMIC_CONDUCTOR, MekanismBlocks.ELITE_THERMODYNAMIC_CONDUCTOR, MekanismBlocks.ULTIMATE_THERMODYNAMIC_CONDUCTOR,
              MekanismBlocks.BASIC_UNIVERSAL_CABLE, MekanismBlocks.ADVANCED_UNIVERSAL_CABLE, MekanismBlocks.ELITE_UNIVERSAL_CABLE, MekanismBlocks.ULTIMATE_UNIVERSAL_CABLE);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new MekCustomArmorRenderProperties(FreeRunnerArmor.ARMORED_FREE_RUNNERS), MekanismItems.ARMORED_FREE_RUNNERS);
        event.registerItem(new MekCustomArmorRenderProperties(FreeRunnerArmor.FREE_RUNNERS), MekanismItems.FREE_RUNNERS);
        event.registerItem(new MekCustomArmorRenderProperties(ChestArmor.JETPACK), MekanismItems.ARMORED_JETPACK, MekanismItems.JETPACK);
        event.registerItem(new MekCustomArmorRenderProperties(ChestArmor.SCUBA_TANK), MekanismItems.SCUBA_TANK);

        event.registerItem(MekaSuitArmor.HELMET, MekanismItems.MEKASUIT_HELMET);
        event.registerItem(MekaSuitArmor.BODYARMOR, MekanismItems.MEKASUIT_BODYARMOR);
        event.registerItem(MekaSuitArmor.PANTS, MekanismItems.MEKASUIT_PANTS);
        event.registerItem(MekaSuitArmor.BOOTS, MekanismItems.MEKASUIT_BOOTS);

        event.registerBlock(RenderPropertiesProvider.boundingParticles(), MekanismBlocks.BOUNDING_BLOCK);
        ClientRegistrationUtil.registerBlockExtensions(event, MekanismBlocks.BLOCKS);
        ClientRegistrationUtil.registerFluidExtensions(event, MekanismFluids.FLUIDS);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        //Add our own custom armor and elytra layer to the various player renderers
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> playerRenderer = event.getPlayerRenderer(skin);
            if (playerRenderer != null) {
                addCustomLayers(EntityTypes.PLAYER, playerRenderer, event.getContext());
            }
        }
        //Add our own custom armor and elytra layer to everything that has an armor layer
        //Note: This includes any modded mobs that have vanilla's HumanoidArmorLayer or ElytraLayer added to them
        for (EntityType<?> entityType : event.getEntityTypes()) {
            if (event.getRenderer(entityType) instanceof LivingEntityRenderer<?, ?, ?> renderer) {
                addCustomLayers(entityType, (LivingEntityRenderer) renderer, event.getContext());
            }
        }
    }

    private static <STATE extends HumanoidRenderState, MODEL extends EntityModel<STATE>> void addCustomLayers(EntityType<?> type,
          LivingEntityRenderer<?, STATE, MODEL> renderer, EntityRendererProvider.Context context) {
        for (RenderLayer<STATE, MODEL> layerRenderer : renderer.layers) {
            //Validate against the layer render being null, as it seems like some mods do stupid things and add in null layers
            //noinspection ConstantValue
            if (layerRenderer != null) {
                //Only allow an exact class match, so we don't add to modded entities that only have a modded extended armor or elytra layer
                Class<?> layerClass = layerRenderer.getClass();
                if (layerClass == HumanoidArmorLayer.class) {
                    //Note: We know that the MODEL is actually an instance of HumanoidModel, or there wouldn't be a
                    //noinspection unchecked,rawtypes
                    renderer.addLayer(new MekanismArmorLayer(renderer, (HumanoidArmorLayer<?, ?, ?>) layerRenderer, context));
                    Mekanism.logger.debug("Added Mekanism Armor Layer to entity of type: {}", Util.getRegisteredName(BuiltInRegistries.ENTITY_TYPE, type));
                    break;
                }
            }
        }
    }
}