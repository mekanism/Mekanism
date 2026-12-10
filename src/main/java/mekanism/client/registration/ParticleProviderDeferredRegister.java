package mekanism.client.registration;

import mekanism.common.registration.MekanismDeferredHolder;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ParticleProviderDeferredRegister extends MekanismDeferredDependentRegister<ParticleType<?>, ParticleProvider<?>> {

    public ParticleProviderDeferredRegister(String namespace) {
        super(ClientRegistries.PARTICLE_PROVIDER, namespace);
    }

    public <OPTIONS extends ParticleOptions> MekanismDeferredHolder<ParticleProvider<?>, ParticleProvider<OPTIONS>> registerSprite(
          DeferredHolder<ParticleType<?>, ? extends ParticleType<OPTIONS>> holder, ParticleResources.SpriteParticleRegistration<OPTIONS> registration) {
        return register(holder, () -> ParticleResources.instantiateSpriteParticleRegistration(holder.value(), registration));
    }
}