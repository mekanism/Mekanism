package mekanism.common.registries;

import mekanism.common.Mekanism;
import mekanism.common.particle.LaserParticleType;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.MekanismDeferredRegister;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

public class MekanismParticleTypes {

    private MekanismParticleTypes() {
    }

    public static final MekanismDeferredRegister<ParticleType<?>> PARTICLE_TYPES = new MekanismDeferredRegister<>(Registries.PARTICLE_TYPE, Mekanism.MODID);

    public static final MekanismDeferredHolder<ParticleType<?>, LaserParticleType> LASER = PARTICLE_TYPES.register("laser", LaserParticleType::new);
    public static final MekanismDeferredHolder<ParticleType<?>, SimpleParticleType> JETPACK_FLAME = PARTICLE_TYPES.register("jetpack_flame", () -> new SimpleParticleType(false));
    public static final MekanismDeferredHolder<ParticleType<?>, SimpleParticleType> JETPACK_SMOKE = PARTICLE_TYPES.register("jetpack_smoke", () -> new SimpleParticleType(false));
    public static final MekanismDeferredHolder<ParticleType<?>, SimpleParticleType> SCUBA_BUBBLE = PARTICLE_TYPES.register("scuba_bubble", () -> new SimpleParticleType(false));
    public static final MekanismDeferredHolder<ParticleType<?>, SimpleParticleType> RADIATION = PARTICLE_TYPES.register("radiation", () -> new SimpleParticleType(false));
}