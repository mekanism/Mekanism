package mekanism.client.registries;

import mekanism.client.particle.JetpackFlameParticle;
import mekanism.client.particle.JetpackSmokeParticle;
import mekanism.client.particle.LaserParticle;
import mekanism.client.particle.RadiationParticle;
import mekanism.client.particle.ScubaBubbleParticle;
import mekanism.client.registration.ParticleProviderDeferredRegister;
import mekanism.common.Mekanism;
import mekanism.common.particle.LaserParticleData;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registries.MekanismParticleTypes;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;

public class MekanismParticleProviders {

    private MekanismParticleProviders() {
    }

    public static final ParticleProviderDeferredRegister PROVIDERS = new ParticleProviderDeferredRegister(Mekanism.MODID);

    public static final MekanismDeferredHolder<ParticleProvider<?>, ParticleProvider<LaserParticleData>> LASER = PROVIDERS.registerSprite(MekanismParticleTypes.LASER, LaserParticle.Factory::new);
    public static final MekanismDeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> JETPACK_FLAME = PROVIDERS.registerSprite(MekanismParticleTypes.JETPACK_FLAME, JetpackFlameParticle.Factory::new);
    public static final MekanismDeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> JETPACK_SMOKE = PROVIDERS.registerSprite(MekanismParticleTypes.JETPACK_SMOKE, JetpackSmokeParticle.Factory::new);
    public static final MekanismDeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SCUBA_BUBBLE = PROVIDERS.registerSprite(MekanismParticleTypes.SCUBA_BUBBLE, ScubaBubbleParticle.Factory::new);
    public static final MekanismDeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> RADIATION = PROVIDERS.registerSprite(MekanismParticleTypes.RADIATION, RadiationParticle.Factory::new);
}