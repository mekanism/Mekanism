package mekanism.additions.client;

import mekanism.additions.common.registries.AdditionsSounds;
import mekanism.client.sound.BaseSoundProvider;
import net.minecraft.data.PackOutput;

public class AdditionsSoundProvider extends BaseSoundProvider {

    public AdditionsSoundProvider(PackOutput output) {
        super(output);
    }

    @Override
    public void registerSounds() {
        addSoundEventWithSubtitle(AdditionsSounds.POP, "pop");
    }
}