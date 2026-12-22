package mekanism.client.gui.element.window.filter.miner;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.gui.element.window.filter.GuiFilter;
import mekanism.client.gui.element.window.filter.GuiFilterHelper;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerGhostTarget.IGhostBlockItemConsumer;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.miner.MinerFilter;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.util.text.BooleanStateDisplay.YesNo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public interface GuiMinerFilterHelper extends GuiFilterHelper<TileEntityDigitalMiner> {

    int MINER_FILTER_WIDTH = 173;

    @Override
    MinerFilter<?> getFilter();

    default void addMinerDefaults(IGuiWrapper gui, int slotOffset, ChildAdder childAdder) {
        childAdder.addChild(new GuiSlot(SlotType.NORMAL, gui, getRelativeX() + 148, getRelativeY() + slotOffset).setRenderHover(true)
              .stored(() -> new ItemStack(getFilter().replaceTarget)).click(GuiFilter.getHandleClickSlot(gui(), GuiFilter.NOT_EMPTY_BLOCK, itemType -> getFilter().replaceTarget = itemType.getItem()))
              .setGhostHandler((IGhostBlockItemConsumer) ingredient -> {
                  getFilter().replaceTarget = ((ItemStack) ingredient).getItem();
                  Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
              }));
        childAdder.addChild(MekanismButton.iconBuilder(gui, _ -> {
                  MinerFilter<?> filter = getFilter();
                  filter.requiresReplacement = !filter.requiresReplacement;
              }).squareBounds(getRelativeX() + 148, getRelativeY() + 45, 14)
              .icon(Mekanism.rl("button/exclamation"))
              .toggleTooltip(() -> getFilter().requiresReplacement, MekanismLang.MINER_REQUIRE_REPLACE.translate(YesNo.YES), MekanismLang.MINER_REQUIRE_REPLACE.translate(YesNo.NO))
              .build());
    }

    @Override
    default GuiMinerFilerSelect getFilterSelect(TileEntityDigitalMiner tile) {
        return new GuiMinerFilerSelect(gui(), tile);
    }
}