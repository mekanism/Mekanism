package mekanism.client.gui.robit;

import java.util.List;
import java.util.function.Supplier;
import mekanism.client.SpecialColors;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.GuiSideHolder;
import mekanism.client.gui.element.bar.GuiHorizontalPowerBar;
import mekanism.client.gui.element.button.MekanismButton;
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
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {
                  PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.GO_HOME, robit));
                  Minecraft.getInstance().gui.setScreen(null);
              }).squareBounds(6, 16, 18)
              .icon(Mekanism.rl("button/home"))
              .tooltip(MekanismLang.ROBIT_TELEPORT)
              .build());
        renameButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> openWindow(new GuiRobitRename(this, 27, 16, robit), () -> renameButton))
              .squareBounds(6, 35, 18)
              .icon(Mekanism.rl("button/rename"))
              .tooltip(MekanismLang.ROBIT_RENAME)
              .build());
        skinButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> openWindow(new GuiRobitSkinSelect(this, 4, -12, robit), () -> skinButton))
              .squareBounds(6, 54, 18)
              .icon(Mekanism.rl("button/skin"))
              .tooltip(MekanismLang.ROBIT_SKIN_SELECT)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.PICKUP_DROPS, robit)))
              .squareBounds(152, 35, 18)
              .icon(Mekanism.rl("button/drop"))
              .tooltip(MekanismLang.ROBIT_TOGGLE_PICKUP)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityGuiInteract(GuiInteractionEntity.FOLLOW, robit)))
              .squareBounds(152, 54, 18)
              .icon(Mekanism.rl("button/follow"))
              .tooltip(MekanismLang.ROBIT_TOGGLE_FOLLOW)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> {//Clicking main button doesn't do anything while already on the main GUI
              }).squareBounds(imageWidth + 3, 10, 18)
              .icon(Mekanism.rl("button/main"))
              .tooltip(ROBIT)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_CRAFTING, robit)))
              .squareBounds(imageWidth + 3, 30, 18)
              .icon(Mekanism.rl("button/crafting"))
              .tooltip(ROBIT_CRAFTING)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_INVENTORY, robit)))
              .squareBounds(imageWidth + 3, 50, 18)
              .icon(Mekanism.rl("button/inventory"))
              .tooltip(ROBIT_INVENTORY)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_SMELTING, robit)))
              .squareBounds(imageWidth + 3, 70, 18)
              .icon(Mekanism.rl("button/smelting"))
              .tooltip(ROBIT_SMELTING)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketEntityButtonPress(ClickedEntityButton.ROBIT_REPAIR, robit)))
              .squareBounds(imageWidth + 3, 90, 18)
              .icon(Mekanism.rl("button/repair"))
              .tooltip(ROBIT_REPAIR)
              .build());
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