package mekanism.client.gui.element.window;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiTexturedElement;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.slot.GuiVirtualSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.qio.IQIOCraftingWindowHolder;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.qio.PacketQIOClearCraftingWindow;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuiCraftingWindow extends GuiWindow {

    private final byte index;

    public GuiCraftingWindow(IGuiWrapper gui, int x, int y, QIOItemViewerContainer container, SelectedWindowData windowData) {
        super(gui, x, y, 124, 80, windowData);
        if (windowData.type() != WindowType.CRAFTING) {
            throw new IllegalArgumentException("Crafting windows must have a crafting window type");
        } else if (windowData.extraData() >= IQIOCraftingWindowHolder.MAX_CRAFTING_WINDOWS) {
            throw new IllegalArgumentException("Crafting window index is too high");
        }
        this.index = windowData.extraData();
        interactionStrategy = InteractionStrategy.ALL;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addChild(new GuiVirtualSlot(this, SlotType.NORMAL, gui, getRelativeX() + 8 + column * 18, getRelativeY() + 18 + row * 18,
                      container.getCraftingWindowSlot(this.index, row * 3 + column)));
            }
        }
        addChild(GuiTexturedElement.rightArrow(gui, getRelativeX() + 70, getRelativeY() + 38).recipeViewerCrafting());
        addChild(new GuiVirtualSlot(this, SlotType.NORMAL, gui, getRelativeX() + 100, getRelativeY() + 36,
              container.getCraftingWindowSlot(this.index, 9)));
        addChild(MekanismButton.iconBuilder(gui, event -> PacketUtils.sendToServer(new PacketQIOClearCraftingWindow(index, event.hasShiftDown())))
              .squareBounds(getRelativeRight() - 20, getRelativeBottom() - 20, 14)
              .icon(Mekanism.rl("button/clear_sides"))
              .tooltip(MekanismLang.CRAFTING_WINDOW_CLEAR)
              .build());
    }

    public byte getIndex() {
        return index;
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        //Increment index by one, so we show: 1, 2, and 3 instead of 0, 1, and 2
        drawTitleText(graphics, MekanismLang.CRAFTING_WINDOW.translate(index + 1), getX(), getY() + 6);
    }
}