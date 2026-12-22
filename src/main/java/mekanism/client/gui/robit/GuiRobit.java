package mekanism.client.gui.robit;

import mekanism.client.SpecialColors;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.tab.GuiSecurityTab;
import mekanism.client.gui.element.tab.window.GuiRecipeBookWindowTab;
import mekanism.common.Mekanism;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.entity.IEntityContainer;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.button.PacketEntityButtonPress;
import mekanism.common.network.to_server.button.PacketEntityButtonPress.ClickedEntityButton;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.UnknownNullability;

public abstract class GuiRobit<CONTAINER extends AbstractContainerMenu & IEntityContainer<EntityRobit>> extends GuiMekanism<CONTAINER> {

    protected final EntityRobit robit;

    /// May be null if init hasn't been called yet, or if the tab doesn't support the recipe book
    @UnknownNullability
    private GuiRecipeBookWindowTab recipeBookWindowTab;

    protected GuiRobit(CONTAINER container, Inventory inv, Component title) {
        super(container, inv, title);
        robit = container.getEntity();
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiSecurityTab(this, robit, 120));
        if (recipeBookComponent != null) {
            recipeBookWindowTab = addRenderableWidget(new GuiRecipeBookWindowTab(this, recipeBookComponent, true, 6, () -> recipeBookWindowTab));
        }
        addRenderableWidget(GuiSideHolder.create(this, imageWidth, 6, 106, false, SpecialColors.TAB_ROBIT_MENU));
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_MAIN, robit)))
              .squareBounds(imageWidth + 3, 10, 18)
              .icon(Mekanism.rl("button/main"))
              .tooltip(GuiRobitMain.ROBIT)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {
                  if (shouldOpenGui(RobitGuiType.CRAFTING)) {
                      PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_CRAFTING, robit));
                  }
              }).squareBounds(imageWidth + 3, 30, 18)
              .icon(Mekanism.rl("button/crafting"))
              .tooltip(GuiRobitMain.ROBIT_CRAFTING)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {
                  if (shouldOpenGui(RobitGuiType.INVENTORY)) {
                      PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_INVENTORY, robit));
                  }
              }).squareBounds(imageWidth + 3, 50, 18)
              .icon(Mekanism.rl("button/inventory"))
              .tooltip(GuiRobitMain.ROBIT_INVENTORY)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {
                  if (shouldOpenGui(RobitGuiType.SMELTING)) {
                      PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_SMELTING, robit));
                  }
              }).squareBounds(imageWidth + 3, 70, 18)
              .icon(Mekanism.rl("button/smelting"))
              .tooltip(GuiRobitMain.ROBIT_SMELTING)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {
                  if (shouldOpenGui(RobitGuiType.REPAIR)) {
                      PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_REPAIR, robit));
                  }
              }).squareBounds(imageWidth + 3, 90, 18)
              .icon(Mekanism.rl("button/repair"))
              .tooltip(GuiRobitMain.ROBIT_REPAIR)
              .build());
    }

    protected abstract boolean shouldOpenGui(RobitGuiType guiType);

    public enum RobitGuiType {
        CRAFTING,
        INVENTORY,
        SMELTING,
        REPAIR
    }
}