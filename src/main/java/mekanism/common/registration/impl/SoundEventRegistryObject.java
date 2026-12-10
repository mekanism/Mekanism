package mekanism.common.registration.impl;

import mekanism.api.text.IHasTranslationKey;
import mekanism.common.registration.MekanismDeferredHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;

public class SoundEventRegistryObject<SOUND extends SoundEvent> extends MekanismDeferredHolder<SoundEvent, SOUND> implements IHasTranslationKey {

    private final String translationKey;

    public SoundEventRegistryObject(ResourceKey<? extends Registry<SoundEvent>> registryKey, Identifier name) {
        super(registryKey, name);
        translationKey = getId().toLanguageKey("sound_event");
    }

    @Override
    public String getTranslationKey() {
        return translationKey;
    }
}