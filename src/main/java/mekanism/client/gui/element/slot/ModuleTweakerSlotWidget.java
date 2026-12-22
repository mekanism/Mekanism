package mekanism.client.gui.element.slot;

import mekanism.client.gui.GuiModuleTweaker;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class ModuleTweakerSlotWidget extends WindowAwareSlotWidget {

    private final int index;

    public ModuleTweakerSlotWidget(GuiModuleTweaker gui, Slot slot, Minecraft minecraft, TooltipProvider tooltipProvider, int index) {
        this.index = index;
        super(gui, slot, minecraft, tooltipProvider);
    }

    @Override
    public void clickSlot(ContainerInput containerInput) {
        GuiModuleTweaker gui = (GuiModuleTweaker) gui();
        if (gui.select(index)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(MekanismSounds.BEEP_ON, 1, 1));
        }
    }
}