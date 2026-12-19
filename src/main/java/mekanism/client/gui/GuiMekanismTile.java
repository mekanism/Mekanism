package mekanism.client.gui;

import mekanism.api.inventory.IInventorySlot;
import mekanism.api.security.IBlockSecurityUtils;
import mekanism.client.gui.element.button.MekanismImageButton;
import mekanism.client.gui.element.tab.GuiRedstoneControlTab;
import mekanism.client.gui.element.tab.GuiSecurityTab;
import mekanism.client.gui.element.tab.GuiXpContainmentTab;
import mekanism.client.gui.element.tab.window.GuiRecipeBookWindowTab;
import mekanism.client.gui.element.tab.window.GuiUpgradeWindowTab;
import mekanism.client.gui.recipe_book.MekanismRecipeBookComponent;
import mekanism.common.Mekanism;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.lib.SupportsXpContainment;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.recipe.lookup.IRecipeLookupHandler;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.IHasDumpButton;
import mekanism.common.tile.interfaces.IRedstoneControl.RedstoneControl;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

public abstract class GuiMekanismTile<TILE extends TileEntityMekanism, CONTAINER extends MekanismTileContainer<TILE>> extends GuiMekanism<CONTAINER> {

    protected final TILE tile;
    /// May be null if init hasn't been called yet. Will be null if the tile doesn't support upgrades.
    @UnknownNullability
    private GuiUpgradeWindowTab upgradeWindowTab;
    /// May be null if init hasn't been called yet. Will be null if the tile doesn't support the recipe book.
    @UnknownNullability
    private GuiRecipeBookWindowTab recipeBookWindowTab;

    protected GuiMekanismTile(CONTAINER container, Inventory inv, Component title) {
        this(container, inv, title, DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT);
    }

    protected GuiMekanismTile(CONTAINER container, Inventory inv, Component title, int imageWidth, int imageHeight) {
        tile = container.getTileEntity();
        super(container, inv, title, imageWidth, imageHeight);
        if (!Mekanism.hooks.isRecipeBookDisabled()) {
            this.recipeBookComponent = createRecipeBookComponent();
        }
    }

    @Nullable
    protected IRecipeLookupHandler<?> getRecipeLookupHandler() {
        return tile instanceof IRecipeLookupHandler<?> recipeLookupHandler ? recipeLookupHandler : null;
    }

    @Nullable
    protected MekanismRecipeBookComponent<?> createRecipeBookComponent() {
        IRecipeLookupHandler<?> recipeLookupHandler = getRecipeLookupHandler();
        if (recipeLookupHandler != null) {
            return new MekanismRecipeBookComponent<>(this, menu, recipeLookupHandler, registryAccess());
        }
        return null;
    }

    public TILE getTileEntity() {
        return tile;
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addGenericTabs();
    }

    protected void addGenericTabs() {
        if (tile.supportsUpgrades()) {
            upgradeWindowTab = addRenderableWidget(new GuiUpgradeWindowTab(this, tile, () -> upgradeWindowTab));
        }
        if (recipeBookComponent != null) {
            recipeBookWindowTab = addRenderableWidget(new GuiRecipeBookWindowTab(this, recipeBookComponent, () -> recipeBookWindowTab));
        }
        if (tile.supportsRedstone()) {
            addRenderableWidget(new GuiRedstoneControlTab(this, tile)
                  .warning(WarningType.REDSTONE_SIGNAL_ABSENT, () -> tile.getControlType() == RedstoneControl.HIGH && !tile.isRedstoneActivated())
                  .warning(WarningType.REDSTONE_SIGNAL_PRESENT, () -> tile.getControlType() == RedstoneControl.LOW && !tile.isRedstoneActivated())
                  .warning(WarningType.REDSTONE_PULSE_REQUIRED, () -> tile.getControlType() == RedstoneControl.PULSE && !tile.isRedstoneActivated()));
        }
        //Note: We check if the capability is present rather than calling hasSecurity so that we don't add the tab to the security desk
        if (tile.getLevel() != null && IBlockSecurityUtils.INSTANCE.securityCapability(tile.getLevel(), tile.getBlockPos(), tile) != null) {
            addSecurityTab();
        }
        IRecipeLookupHandler<?> recipeLookupHandler = getRecipeLookupHandler();
        if (recipeLookupHandler != null) {
            addRenderableWidget(new GuiXpContainmentTab(this, recipeLookupHandler, false, 90));
        } else if (tile instanceof SupportsXpContainment supportsXpContainment) {
            addRenderableWidget(new GuiXpContainmentTab(this, supportsXpContainment, false, 90, false));
        }
    }

    protected void addSecurityTab() {
        addRenderableWidget(new GuiSecurityTab(this, tile));
    }

    @Override
    public Level getLevel() {
        Level level = tile.getLevel();
        return level == null ? super.getLevel() : level;
    }

    @Nullable
    public IInventorySlot getHoveredInventorySlot() {
        SlotWidget hoveredSlot = getHoveredSlot();
        if (hoveredSlot != null && hoveredSlot.slot() instanceof InventoryContainerSlot slot) {
            return slot.getInventorySlot();
        }
        return null;
    }

    protected MekanismImageButton dumpButton(int x, int y) {
        if (!(this instanceof IHasDumpButton)) {
            throw new IllegalStateException("Dump buttons should not be created for GUIs that don't have dump buttons");
        }
        MekanismImageButton button = new MekanismImageButton(this, x, y, 21, 10, Mekanism.rl("button/dump"),
              _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.DUMP_BUTTON, tile)));
        button.setButtonBackground(null);
        return button;
    }
}