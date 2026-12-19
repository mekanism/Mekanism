package mekanism.client.gui.robit;

import java.util.List;
import java.util.function.Supplier;
import mekanism.client.SpecialColors;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.bar.GuiHorizontalPowerBar;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.button.MekanismImageButton;
import mekanism.client.gui.element.tab.GuiSecurityTab;
import mekanism.client.gui.element.window.GuiRobitRename;
import mekanism.client.gui.element.window.GuiRobitSkinSelect;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.entity.robit.MainRobitContainer;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketEntityGuiInteract;
import mekanism.common.network.to_server.PacketEntityGuiInteract.GuiInteractionEntity;
import mekanism.common.network.to_server.button.PacketEntityButtonPress;
import mekanism.common.network.to_server.button.PacketEntityButtonPress.ClickedEntityButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.UnknownNullability;

public class GuiRobitMain extends GuiMekanism<MainRobitContainer> {

    static final Tooltip ROBIT = TooltipUtils.create(MekanismLang.ROBIT);
    static final Tooltip ROBIT_CRAFTING = TooltipUtils.create(MekanismLang.ROBIT_CRAFTING);
    static final Tooltip ROBIT_INVENTORY = TooltipUtils.create(MekanismLang.ROBIT_INVENTORY);
    static final Tooltip ROBIT_SMELTING = TooltipUtils.create(MekanismLang.ROBIT_SMELTING);
    static final Tooltip ROBIT_REPAIR = TooltipUtils.create(MekanismLang.ROBIT_REPAIR);

    private final EntityRobit robit;
    @UnknownNullability//Initialized in addGuiElements
    private MekanismButton renameButton;
    @UnknownNullability//Initialized in addGuiElements
    private MekanismButton skinButton;

    public GuiRobitMain(MainRobitContainer container, Inventory inv, Component title) {
        robit = container.getEntity();
        super(container, inv, title);
        dynamicSlots = true;
    }

    private void openWindow(GuiWindow window, Supplier<? extends AbstractWidget> elementSupplier) {
        window.setListenerTab(elementSupplier);
        elementSupplier.get().active = false;
        addWindow(window);
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiSecurityTab(this, robit, 120));
        addRenderableWidget(GuiSideHolder.create(this, imageWidth, 6, 106, false, SpecialColors.TAB_ROBIT_MENU));
        addRenderableWidget(new GuiInnerScreen(this, 27, 16, 122, 56, () -> List.of(
              MekanismLang.ROBIT_GREETING.translate(robit.getName()),
              CommonComponents.EMPTY,
              MekanismLang.ENERGY.translate(energyDisplayOf(robit.getEnergyContainer().getAmountAsLong())),
              MekanismLang.ROBIT_FOLLOWING.translate(robit.getFollowing()),
              MekanismLang.ROBIT_DROP_PICKUP.translate(robit.getDropPickup()),
              MekanismLang.ROBIT_OWNER.translate(robit.getOwnerName())
        ))).clearFormat().clearSpacing().clearScale().padding(2);
        addRenderableWidget(new GuiHorizontalPowerBar(this, robit.getEnergyContainer(), 27, 74, 120));
        addRenderableWidget(new MekanismImageButton(this, 6, 16, 18, Mekanism.rl("button/home"), _ -> {
            PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.GO_HOME, robit));
            Minecraft.getInstance().gui.setScreen(null);
            return true;
        })).setTooltip(MekanismLang.ROBIT_TELEPORT);
        renameButton = addRenderableWidget(new MekanismImageButton(this, 6, 35, 18, Mekanism.rl("button/rename"), _ -> {
            openWindow(new GuiRobitRename(this, 27, 16, robit), () -> renameButton);
            return true;
        }));
        renameButton.setTooltip(MekanismLang.ROBIT_RENAME);
        skinButton = addRenderableWidget(new MekanismImageButton(this, 6, 54, 18, Mekanism.rl("button/skin"), _ -> {
            openWindow(new GuiRobitSkinSelect(this, 4, -12, robit), () -> skinButton);
            return true;
        }));
        skinButton.setTooltip(MekanismLang.ROBIT_SKIN_SELECT);
        addRenderableWidget(new MekanismImageButton(this, 152, 35, 18, Mekanism.rl("button/drop"),
              _ -> PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.PICKUP_DROPS, robit))))
              .setTooltip(MekanismLang.ROBIT_TOGGLE_PICKUP);
        addRenderableWidget(new MekanismImageButton(this, 152, 54, 18, Mekanism.rl("button/follow"), _ ->
              PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.FOLLOW, robit))))
              .setTooltip(MekanismLang.ROBIT_TOGGLE_FOLLOW);
        addRenderableWidget(new MekanismImageButton(this, imageWidth + 3, 10, 18, Mekanism.rl("button/main"), _ -> {
            //Clicking main button doesn't do anything while already on the main GUI
            return true;
        })).setTooltip(ROBIT);
        addRenderableWidget(new MekanismImageButton(this, imageWidth + 3, 30, 18, Mekanism.rl("button/crafting"),
              _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_CRAFTING, robit))))
              .setTooltip(ROBIT_CRAFTING);
        addRenderableWidget(new MekanismImageButton(this, imageWidth + 3, 50, 18, Mekanism.rl("button/inventory"),
              _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_INVENTORY, robit))))
              .setTooltip(ROBIT_INVENTORY);
        addRenderableWidget(new MekanismImageButton(this, imageWidth + 3, 70, 18, Mekanism.rl("button/smelting"),
              _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_SMELTING, robit))))
              .setTooltip(ROBIT_SMELTING);
        addRenderableWidget(new MekanismImageButton(this, imageWidth + 3, 90, 18, Mekanism.rl("button/repair"),
              _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_REPAIR, robit))))
              .setTooltip(ROBIT_REPAIR);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        renderTitleText(graphics);
    }

    @Override
    public Level getLevel() {
        return robit.level();
    }
}