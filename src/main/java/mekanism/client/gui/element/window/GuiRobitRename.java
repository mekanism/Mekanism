package mekanism.client.gui.element.window;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.text.GuiTextField;
import mekanism.common.MekanismLang;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.robit.PacketRobitName;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuiRobitRename extends GuiWindow {

    private final EntityRobit robit;

    public GuiRobitRename(IGuiWrapper gui, int x, int y, EntityRobit robit) {
        super(gui, x, y, 172, 58, WindowType.RENAME);
        this.robit = robit;
        GuiTextField nameChangeField = addChild(new GuiTextField(gui, this, getRelativeX() + 21, getRelativeY() + 17, width - 42, 12))
              .setEnterHandler(this::changeName)
              .setMaxLength(PacketRobitName.MAX_NAME_LENGTH);
        nameChangeField.setCanLoseFocus(false);
        nameChangeField.allowColoredText();
        addChild(MekanismButton.builder(gui, MekanismLang.BUTTON_CONFIRM, _ -> changeName(nameChangeField))
              .bounds(getRelativeX() + 56, getRelativeY() + 32, 60, 20)
              .build());
        setFocused(nameChangeField);
    }

    private boolean changeName(GuiTextField nameChangeField) {
        String name = nameChangeField.getText().trim();
        if (PacketRobitName.hasContent(name)) {
            PacketUtils.sendToServer(new PacketRobitName(robit, name));
            close();
            return true;
        }
        return false;
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        drawTitleText(graphics, MekanismLang.ROBIT_RENAME.translate(), getX(), getY() + 7);
    }

    @Override
    protected boolean isFocusOverlay() {
        return true;
    }
}