package mekanism.additions.client.registries;

import mekanism.additions.client.render.entity.BabyBoggedRenderer;
import mekanism.additions.client.render.entity.BabyCreeperRenderer;
import mekanism.additions.client.render.entity.BabyEndermanRenderer;
import mekanism.additions.client.render.entity.BabyParchedRenderer;
import mekanism.additions.client.render.entity.BabySkeletonRenderer;
import mekanism.additions.client.render.entity.BabyStrayRenderer;
import mekanism.additions.client.render.entity.BabyWitherSkeletonRenderer;
import mekanism.additions.client.render.entity.BalloonRenderer;
import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.entity.EntityBalloon;
import mekanism.additions.common.entity.baby.EntityBabyBogged;
import mekanism.additions.common.entity.baby.EntityBabyCreeper;
import mekanism.additions.common.entity.baby.EntityBabyEnderman;
import mekanism.additions.common.entity.baby.EntityBabyParched;
import mekanism.additions.common.entity.baby.EntityBabySkeleton;
import mekanism.additions.common.entity.baby.EntityBabyStray;
import mekanism.additions.common.entity.baby.EntityBabyWitherSkeleton;
import mekanism.additions.common.registries.AdditionsEntityTypes;
import mekanism.client.registration.MekanismDeferredDependentRegister;
import mekanism.common.registration.MekanismDeferredHolder;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;

public class AdditionsEntityRenderers {

    private AdditionsEntityRenderers() {
    }

    public static final MekanismDeferredDependentRegister<EntityType<?>, EntityRendererProvider<?>> RENDERERS = new MekanismDeferredDependentRegister<>(ClientRegistries.ENTITY_RENDERER, MekanismAdditions.MODID);

    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<PrimedTnt>> OBSIDIAN_TNT = RENDERERS.register(AdditionsEntityTypes.OBSIDIAN_TNT, () -> TntRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBalloon>> BALLOON = RENDERERS.register(AdditionsEntityTypes.BALLOON, () -> BalloonRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabyBogged>> BABY_BOGGED = RENDERERS.register(AdditionsEntityTypes.BABY_BOGGED, () -> BabyBoggedRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabyCreeper>> BABY_CREEPER = RENDERERS.register(AdditionsEntityTypes.BABY_CREEPER, () -> BabyCreeperRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabyEnderman>> BABY_ENDERMAN = RENDERERS.register(AdditionsEntityTypes.BABY_ENDERMAN, () -> BabyEndermanRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabyParched>> BABY_PARCHED = RENDERERS.register(AdditionsEntityTypes.BABY_PARCHED, () -> BabyParchedRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabySkeleton>> BABY_SKELETON = RENDERERS.register(AdditionsEntityTypes.BABY_SKELETON, () -> BabySkeletonRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabyStray>> BABY_STRAY = RENDERERS.register(AdditionsEntityTypes.BABY_STRAY, () -> BabyStrayRenderer::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityBabyWitherSkeleton>> BABY_WITHER_SKELETON = RENDERERS.register(AdditionsEntityTypes.BABY_WITHER_SKELETON, () -> BabyWitherSkeletonRenderer::new);
}