package mekanism.client.gui.element.window;

import mekanism.api.robit.RobitSkin;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.scroll.GuiRobitSkinSelectScroll;
import mekanism.client.gui.robit.GuiRobitMain;
import mekanism.common.MekanismLang;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketEntityGuiInteract;
import mekanism.common.network.to_server.PacketEntityGuiInteract.GuiInteractionEntity;
import mekanism.common.network.to_server.robit.PacketRobitSkin;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.ResourceKey;

public class GuiRobitSkinSelect extends GuiWindow {

    private final GuiRobitSkinSelectScroll selection;
    private final EntityRobit robit;

    public GuiRobitSkinSelect(GuiRobitMain gui, int x, int y, EntityRobit robit) {
        super(gui, x, y, 168, 190, WindowType.SKIN_SELECT);
        this.robit = robit;
        selection = addChild(new GuiRobitSkinSelectScroll(gui(), getRelativeX() + 6, getRelativeY() + 18, this.robit, () -> gui.getMenu().getUnlockedSkins()));
        addChild(MekanismButton.builder(gui, MekanismLang.BUTTON_CANCEL, this::close)
              .bounds(getRelativeX() + width / 2 - 61, getRelativeY() + 165, 60, 20)
              .build());
        addChild(MekanismButton.builder(gui, MekanismLang.BUTTON_CONFIRM, _ -> {
                  ResourceKey<RobitSkin> selectedSkin = selection.getSelectedSkin();
                  if (selectedSkin != this.robit.getSkinId()) {
                      PacketUtils.sendToServer(new PacketRobitSkin(this.robit, selectedSkin));
                  }
                  close();
              })
              .bounds(getRelativeX() + width / 2 + 1, getRelativeY() + 165, 60, 20)
              .build());
        gui.getMenu().startTracking(MekanismContainer.SKIN_SELECT_WINDOW, gui.getMenu());
        PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.CONTAINER_TRACK_SKIN_SELECT, this.robit, MekanismContainer.SKIN_SELECT_WINDOW));
    }

    @Override
    public void close() {
        super.close();
        PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.CONTAINER_STOP_TRACKING, robit, MekanismContainer.SKIN_SELECT_WINDOW));
        ((MekanismContainer) ((GuiMekanism<?>) gui()).getMenu()).stopTracking(MekanismContainer.SKIN_SELECT_WINDOW);
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        drawTitleText(graphics, MekanismLang.ROBIT_SKIN_SELECT.translate(), getX(), getY() + 7);
    }

    @Override
    protected boolean isFocusOverlay() {
        return true;
    }
}