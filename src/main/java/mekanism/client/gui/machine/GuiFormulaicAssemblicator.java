package mekanism.client.gui.machine;

import mekanism.client.gui.GuiConfigurableTile;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.component.FormulaComponent;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.container.tile.FormulaicAssemblicatorContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tile.machine.TileEntityFormulaicAssemblicator;
import mekanism.common.util.text.BooleanStateDisplay.OnOff;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.UnknownNullability;

public class GuiFormulaicAssemblicator extends GuiConfigurableTile<TileEntityFormulaicAssemblicator, FormulaicAssemblicatorContainer> {

    @UnknownNullability
    private MekanismButton encodeButton, stockControlButton, fillButton, craftSingleButton, craftAvailableButton, autoToggleButton;

    public GuiFormulaicAssemblicator(FormulaicAssemblicatorContainer container, Inventory inv, Component title) {
        super(container, inv, title, DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT + 64);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.energyContainer(), 159, 15)).warning(WarningType.NOT_ENOUGH_ENERGY, () -> {
            if (tile.getAutoMode() && tile.hasRecipe()) {
                MachineEnergyContainer<TileEntityFormulaicAssemblicator> energyContainer = tile.energyContainer();
                return energyContainer.getEnergyPerTick() > energyContainer.getAmountAsLong();
            }
            return false;
        });
        //Overwrite the output slots with a "combined" slot
        addRenderableWidget(new GuiSlot(SlotType.OUTPUT, this, 115, 16, 36, 54));
        addRenderableWidget(new GuiProgress(() -> tile.getOperatingTicks() / (float) tile.getTicksRequired(), ProgressType.TALL_RIGHT, this, 86, 43).recipeViewerCrafting());
        addRenderableWidget(new GuiEnergyTab(this, tile.energyContainer(), tile::usedEnergy));
        addRenderableWidget(new GuiSlot(this, 88, 22).with(() -> tile.hasRecipe() ? SlotOverlay.CHECK : SlotOverlay.X));
        encodeButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.ENCODE_FORMULA, tile)))
              .squareBounds(7, 45, 14)
              .icon(Mekanism.rl("button/encode_formula"))
              .tooltip(MekanismLang.ENCODE_FORMULA)
              .build());
        stockControlButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.STOCK_CONTROL_BUTTON, tile)))
              .squareBounds(26, 75, 16)
              .icon(Mekanism.rl("button/stock_control"))
              .toggleTooltip(tile::getStockControl, MekanismLang.STOCK_CONTROL.translate(OnOff.ON), MekanismLang.STOCK_CONTROL.translate(OnOff.OFF))
              .build());

        fillButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {
                  GuiInteraction interaction = tile.formula.isEmpty() ? GuiInteraction.EMPTY_GRID : GuiInteraction.FILL_GRID;
                  PacketUtils.sendToServer(new PacketGuiInteract(interaction, tile));
              })
              .squareBounds(44, 75, 16)
              .toggleIcon(() -> tile.formula.isEmpty(), Mekanism.rl("button/empty"), Mekanism.rl("button/fill"))
              .toggleTooltip(() -> tile.formula.isEmpty(), MekanismLang.EMPTY_ASSEMBLICATOR, MekanismLang.FILL_ASSEMBLICATOR)
              .build());
        craftSingleButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.CRAFT_SINGLE, tile)))
              .squareBounds(71, 75, 16)
              .icon(Mekanism.rl("button/craft_single"))
              .tooltip(MekanismLang.CRAFT_SINGLE)
              .build());
        craftAvailableButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.CRAFT_ALL, tile)))
              .squareBounds(89, 75, 16)
              .icon(Mekanism.rl("button/craft_available"))
              .tooltip(MekanismLang.CRAFT_AVAILABLE)
              .build());
        autoToggleButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.NEXT_MODE, tile)))
              .squareBounds(107, 75, 16)
              .icon(Mekanism.rl("button/auto_toggle"))
              .toggleTooltip(tile::getAutoMode, MekanismLang.AUTO_MODE.translate(OnOff.ON), MekanismLang.AUTO_MODE.translate(OnOff.OFF))
              .build());
        updateButtonStates();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateButtonStates();
    }

    private void updateButtonStates() {
        if (encodeButton != null && stockControlButton != null && fillButton != null && craftSingleButton != null && craftAvailableButton != null && autoToggleButton != null) {
            if (!tile.getAutoMode() && tile.hasRecipe() && !tile.hasValidFormula()) {
                //Validate if we can encode it
                ItemResource resource = tile.getFormulaSlot().resource();
                if (!resource.isEmpty() && MekanismItems.CRAFTING_FORMULA.is(resource)) {
                    encodeButton.active = resource.getOrDefault(MekanismDataComponents.FORMULA_HOLDER, FormulaComponent.EMPTY).isEmpty();
                } else {
                    encodeButton.active = false;
                }
            } else {
                encodeButton.active = false;
            }
            stockControlButton.active = autoToggleButton.active = tile.hasValidFormula();
            fillButton.active = !tile.getAutoMode();
            craftAvailableButton.active = craftSingleButton.active = !tile.getAutoMode() && tile.hasRecipe();
        }
    }

    @Override
    protected ItemStack checkValidity(int slotIndex) {
        int i = slotIndex - 21;
        if (i >= 0 && tile.hasValidFormula()) {
            ItemStack stack = tile.formula.getInputStack(i);
            if (!stack.isEmpty()) {
                Slot slot = menu.slots.get(slotIndex);
                //Only render the "correct" item in the gui slot if we don't already have that item there
                if (slot.getItem().isEmpty() || !tile.formula.isIngredientInPos(getLevel(), ItemResource.of(slot.getItem()), i)) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }
}