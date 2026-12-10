package mekanism.client.registries;

import mekanism.client.registration.MekanismDeferredDependentRegister;
import mekanism.client.render.entity.RenderFlame;
import mekanism.client.render.entity.RenderRobit;
import mekanism.common.Mekanism;
import mekanism.common.entity.EntityFlame;
import mekanism.common.entity.EntityRobit;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registries.MekanismEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;

public class MekanismEntityRenderers {

    private MekanismEntityRenderers() {
    }

    public static final MekanismDeferredDependentRegister<EntityType<?>, EntityRendererProvider<?>> RENDERERS = new MekanismDeferredDependentRegister<>(ClientRegistries.ENTITY_RENDERER, Mekanism.MODID);

    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityRobit>> ROBIT = RENDERERS.register(MekanismEntityTypes.ROBIT, () -> RenderRobit::new);
    public static final MekanismDeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EntityFlame>> FLAME = RENDERERS.register(MekanismEntityTypes.FLAME, () -> RenderFlame::new);
}