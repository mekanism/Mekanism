package mekanism.client.gui.element.window;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import mekanism.api.upgrade.Upgrade;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.button.DigitalButton;
import mekanism.client.gui.element.custom.GuiSupportedUpgrades;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.scroll.GuiUpgradeScrollList;
import mekanism.client.gui.element.slot.GuiVirtualSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.network.to_server.PacketRemoveUpgrade;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.component.TileComponentUpgrade;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public class GuiUpgradeWindow extends GuiWindow {

    private final Map<Holder<Upgrade>, WrappedTextRenderer> upgradeTypeData = new HashMap<>();
    private final WrappedTextRenderer noSelection = new WrappedTextRenderer(this, MekanismLang.UPGRADE_NO_SELECTION.translate());
    private final TileEntityMekanism tile;
    private final DigitalButton removeButton;
    private final GuiUpgradeScrollList scrollList;
    private final GuiInnerScreen rightScreen;

    private long msSelected;

    public GuiUpgradeWindow(IGuiWrapper gui, int x, int y, TileEntityMekanism tile, SelectedWindowData windowData) {
        super(gui, x, y, 198, 76 + Math.max(18, 12 * GuiSupportedUpgrades.calculateNeededRows(gui)), windowData);
        if (windowData.type() != WindowType.UPGRADE) {
            throw new IllegalArgumentException("Upgrade windows must have an upgrade window type");
        }
        this.tile = tile;
        interactionStrategy = InteractionStrategy.ALL;
        TileComponentUpgrade upgradeComponent = Objects.requireNonNull(this.tile.getComponent(), "Attempted to create an upgrade window for a tile that doesn't support upgrades");
        scrollList = addChild(new GuiUpgradeScrollList(gui, getRelativeX() + 6, getRelativeY() + 18, 50, upgradeComponent, () -> {
            updateEnabledButtons();
            msSelected = Util.getMillis();
        }));
        addChild(new GuiSupportedUpgrades(gui, getRelativeX() + 6, getRelativeY() + 68, upgradeComponent.getSupportedTypes(), tile::getUpgradeRegistry));
        rightScreen = addChild(new GuiInnerScreen(gui, scrollList.getRelativeRight(), getRelativeY() + 18, 59, 50));
        addChild(new GuiProgress(upgradeComponent::getScaledUpgradeProgress, ProgressType.INSTALLING, gui, rightScreen.getRelativeRight() + 3, getRelativeY() + 37));
        addChild(new GuiProgress(() -> 0, ProgressType.UNINSTALLING, gui, rightScreen.getRelativeRight() + 3, getRelativeY() + 58));
        removeButton = addChild(new DigitalButton(gui, scrollList.getRelativeRight() + 1, getRelativeY() + 54, 56, 12, MekanismLang.UPGRADE_UNINSTALL, event -> {
            Holder<Upgrade> selectedType = scrollList.getSelection();
            if (selectedType != null) {
                PacketUtils.sendToServer(new PacketRemoveUpgrade(this.tile.getBlockPos(), selectedType, event.hasShiftDown()));
            }
        }));
        removeButton.setTooltip(Tooltip.create(MekanismLang.UPGRADE_UNINSTALL_TOOLTIP.translate()));
        MekanismTileContainer<?> container = (MekanismTileContainer<?>) ((GuiMekanism<?>) gui()).getMenu();
        addChild(new GuiVirtualSlot(this, SlotType.NORMAL, gui, rightScreen.getRelativeRight() + 2, getRelativeY() + 18, container.getUpgradeSlot()));
        addChild(new GuiVirtualSlot(this, SlotType.NORMAL, gui, rightScreen.getRelativeRight() + 2, getRelativeY() + 72, container.getUpgradeOutputSlot()));
        updateEnabledButtons();
        container.startTracking(MekanismContainer.UPGRADE_WINDOW, upgradeComponent);
        PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.CONTAINER_TRACK_UPGRADES, this.tile, MekanismContainer.UPGRADE_WINDOW));
    }

    @Override
    public void close() {
        super.close();
        PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.CONTAINER_STOP_TRACKING, tile, MekanismContainer.UPGRADE_WINDOW));
        ((MekanismContainer) ((GuiMekanism<?>) gui()).getMenu()).stopTracking(MekanismContainer.UPGRADE_WINDOW);
    }

    private void updateEnabledButtons() {
        removeButton.active = scrollList.hasSelection();
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        drawTitleText(graphics, MekanismLang.UPGRADES.translate(), getX(), getY() + 5);
    }

    @Override
    protected void extractChildrenRenderState(GuiGraphicsExtractor graphics) {
        super.extractChildrenRenderState(graphics);
        Holder<Upgrade> selectedType = scrollList.getSelection();
        if (selectedType != null) {
            int amount = tile.getUpgrades(selectedType);
            WrappedTextRenderer textRenderer = upgradeTypeData.get(selectedType);
            if (textRenderer == null) {
                textRenderer = new WrappedTextRenderer(this, MekanismLang.UPGRADE_TYPE.translate(selectedType));
                upgradeTypeData.put(selectedType, textRenderer);
            }
            int screenWidth = rightScreen.getWidth() - 2;
            int lines = textRenderer.renderWithScale(graphics, rightScreen.getX() + 2, rightScreen.getY() + 2, TextAlignment.LEFT, screenTextColor(), screenWidth - 2, 0.6F);
            int textY = rightScreen.getY() + 4 + 6 * lines;
            drawScaledScrollingString(graphics, MekanismLang.UPGRADE_COUNT.translate(amount, selectedType.value().max()), rightScreen.getX(), textY,  TextAlignment.LEFT,
                  screenTextColor(), screenWidth, 2, false, 0.6F, msSelected);
            for (Component component : tile.getUpgradeWindowInfo(selectedType)) {
                //Note: We add the six here instead of after to account for the line above this for loop that draws the upgrade count
                textY += 6;
                drawScaledScrollingString(graphics, component, rightScreen.getX(), textY, TextAlignment.LEFT, screenTextColor(), screenWidth, 2, false, 0.6F, msSelected);
            }
        } else {
            noSelection.renderWithScale(graphics, rightScreen.getX() + 2, rightScreen.getY() + 2, TextAlignment.LEFT, screenTextColor(), 56, 0.8F);
        }
    }
}