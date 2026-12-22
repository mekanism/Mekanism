package mekanism.client.gui.machine;

import java.util.ArrayList;
import java.util.List;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiDigitalSwitch;
import mekanism.client.gui.element.GuiDigitalSwitch.SwitchType;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.tab.GuiEnergyTab;
import mekanism.client.gui.element.tab.GuiVisualsTab;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.energy.MinerEnergyContainer;
import mekanism.common.content.miner.MinerFilter;
import mekanism.common.content.miner.ThreadMinerSearch.State;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.network.to_server.button.PacketTileButtonPress;
import mekanism.common.network.to_server.button.PacketTileButtonPress.ClickedTileButton;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.util.text.TextUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.UnknownNullability;

public class GuiDigitalMiner extends GuiMekanismTile<TileEntityDigitalMiner, MekanismTileContainer<TileEntityDigitalMiner>> {

    private static final Identifier EJECT = Mekanism.rl("switch/eject");
    private static final Identifier INPUT = Mekanism.rl("switch/input");
    private static final Identifier SILK = Mekanism.rl("switch/silk");

    @UnknownNullability
    private MekanismButton startButton, stopButton, configButton;

    public GuiDigitalMiner(MekanismTileContainer<TileEntityDigitalMiner> container, Inventory inv, Component title) {
        super(container, inv, title, DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT + 76);
        dynamicSlots = true;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        int missingStackX = 64;
        addRenderableWidget(new GuiInnerScreen(this, 7, 19, 77, 69, () -> {
            List<Component> list = new ArrayList<>();
            ILangEntry runningType;
            MinerEnergyContainer energyContainer = tile.energyContainer();
            if (energyContainer.getEnergyPerTick() > energyContainer.getCapacityAsLong()) {
                runningType = MekanismLang.MINER_LOW_POWER;
            } else if (tile.isRunning()) {
                runningType = MekanismLang.MINER_RUNNING;
            } else {
                runningType = MekanismLang.IDLE;
            }
            list.add(runningType.translate());
            list.add(tile.searcher.state.getTextComponent());
            list.add(MekanismLang.MINER_TO_MINE.translate(TextUtils.format(tile.getToMine())));
            return list;
        }) {
            @Override
            protected int getMaxTextWidth(int row) {
                if (row < 2) {
                    return missingStackX - getRelativeX() + 4;
                }
                return super.getMaxTextWidth(row);
            }
        }).clearSpacing().clearFormat();
        addRenderableWidget(new GuiDigitalSwitch(this, 19, 56, EJECT, tile::getDoEject, _ ->
              PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.AUTO_EJECT_BUTTON, tile)), SwitchType.LOWER_ICON))
              .setTooltip(MekanismLang.AUTO_EJECT);
        addRenderableWidget(new GuiDigitalSwitch(this, 38, 56, INPUT, tile::getDoPull, _ ->
              PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.AUTO_PULL_BUTTON, tile)), SwitchType.LOWER_ICON))
              .setTooltip(MekanismLang.AUTO_PULL);
        addRenderableWidget(new GuiDigitalSwitch(this, 57, 56, SILK, tile::getSilkTouch, _ ->
              PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.SILK_TOUCH_BUTTON, tile)), SwitchType.LOWER_ICON))
              .setTooltip(MekanismLang.MINER_SILK);
        addRenderableWidget(new GuiVerticalPowerBar(this, tile.energyContainer(), 157, 39, 47))
              .warning(WarningType.NOT_ENOUGH_ENERGY, () -> {
                  MinerEnergyContainer energyContainer = tile.energyContainer();
                  return energyContainer.getEnergyPerTick() > energyContainer.getAmountAsLong();
              });
        addRenderableWidget(new GuiVisualsTab(this, tile));
        addRenderableWidget(new GuiSlot(this, missingStackX, 21).validity(() -> tile.missingStack)
              .with(() -> tile.missingStack.isEmpty() ? SlotOverlay.CHECK : null)
              .hover(element -> ((GuiDigitalMiner) element.gui()).tile.missingStack.isEmpty() ? TooltipUtils.create(MekanismLang.MINER_WELL) : TooltipUtils.create(MekanismLang.MINER_MISSING_BLOCK)));
        addRenderableWidget(new GuiEnergyTab(this, gui -> {
            MinerEnergyContainer energyContainer = tile.energyContainer();
            return List.of(
                  MekanismLang.MINER_ENERGY_CAPACITY.translate(gui.energyDisplayOf(energyContainer.getCapacityAsLong())),
                  MekanismLang.NEEDED_PER_TICK.translate(gui.energyDisplayOf(energyContainer.getEnergyPerTick())),
                  MekanismLang.MINER_BUFFER_FREE.translate(gui.energyDisplayOf(energyContainer.getNeededAsLong()))
            );
        }));

        int buttonStart = 19;
        startButton = addRenderableWidget(MekanismButton.builder(this, MekanismLang.BUTTON_START, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.START_BUTTON, tile)))
              .bounds(87, buttonStart, 61, 18)
              .build());
        stopButton = addRenderableWidget(MekanismButton.builder(this, MekanismLang.BUTTON_STOP, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.STOP_BUTTON, tile)))
              .bounds(87, buttonStart + 17, 61, 18)
              .build());
        configButton = addRenderableWidget(MekanismButton.builder(this, MekanismLang.BUTTON_CONFIG, _ -> PacketUtils.sendToServer(new PacketTileButtonPress(ClickedTileButton.DIGITAL_MINER_CONFIG, tile)))
              .bounds(87, buttonStart + 34, 61, 18)
              .build());
        addRenderableWidget(MekanismButton.builder(this, MekanismLang.MINER_RESET, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.RESET_BUTTON, tile)))
              .bounds(87, buttonStart + 51, 61, 18)
              .build());
        trackWarning(WarningType.FILTER_HAS_BLACKLISTED_ELEMENT, () -> tile.getFilterManager().anyEnabledMatch(MinerFilter::hasBlacklistedElement));
        trackWarning(WarningType.NO_SPACE_IN_OUTPUT_OVERFLOW, tile::hasOverflow);
        updateButtonStates();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateButtonStates();
    }

    private void updateButtonStates() {
        if (startButton != null && stopButton != null && configButton != null) {
            configButton.active = tile.searcher.state == State.IDLE;
            startButton.active = configButton.active || !tile.isRunning();
            stopButton.active = !startButton.active;
        }
    }
}