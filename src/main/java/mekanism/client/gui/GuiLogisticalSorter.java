package mekanism.client.gui;

import mekanism.client.gui.element.button.ColorButton;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.gui.element.window.filter.transporter.GuiSorterFilerSelect;
import mekanism.client.gui.element.window.filter.transporter.GuiSorterItemStackFilter;
import mekanism.client.gui.element.window.filter.transporter.GuiSorterModIDFilter;
import mekanism.client.gui.element.window.filter.transporter.GuiSorterTagFilter;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.filter.IFilter;
import mekanism.common.content.filter.IItemStackFilter;
import mekanism.common.content.filter.IModIDFilter;
import mekanism.common.content.filter.ITagFilter;
import mekanism.common.content.transporter.SorterFilter;
import mekanism.common.content.transporter.SorterItemStackFilter;
import mekanism.common.content.transporter.SorterModIDFilter;
import mekanism.common.content.transporter.SorterTagFilter;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.tile.TileEntityLogisticalSorter;
import mekanism.common.util.TransporterUtils;
import mekanism.common.util.text.BooleanStateDisplay.OnOff;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

public class GuiLogisticalSorter extends GuiFilterHolder<SorterFilter<?>, TileEntityLogisticalSorter, MekanismTileContainer<TileEntityLogisticalSorter>> {

    public GuiLogisticalSorter(MekanismTileContainer<TileEntityLogisticalSorter> container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiSlot(SlotType.NORMAL, this, 12, 136));
        addRenderableWidget(MekanismButton.builder(this, MekanismLang.BUTTON_NEW_FILTER, _ -> addWindow(new GuiSorterFilerSelect(this, tile)))
              .bounds(96, 136, 156, 20)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.SINGLE_ITEM_BUTTON, tile)))
              .squareBounds(12, 46, 14)
              .icon(Mekanism.rl("button/single"))
              .tooltip(MekanismLang.SORTER_SINGLE_ITEM_DESCRIPTION)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.ROUND_ROBIN_BUTTON, tile)))
              .squareBounds(12, 76, 14)
              .icon(Mekanism.rl("button/round_robin"))
              .tooltip(MekanismLang.SORTER_ROUND_ROBIN_DESCRIPTION)
              .build());
        addRenderableWidget(MekanismButton.iconBuilder(this, _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.AUTO_EJECT_BUTTON, tile)))
              .squareBounds(12, 106, 14)
              .icon(Mekanism.rl("button/auto_eject"))
              .tooltip(MekanismLang.SORTER_AUTO_EJECT_DESCRIPTION)
              .build());
        addRenderableWidget(new ColorButton(this, 13, 137, 16, 16, () -> tile.color,
              event -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.CHANGE_COLOR, tile, event.hasShiftDown() ? -1 : TransporterUtils.getColorIndex(TransporterUtils.increment(tile.color)))),
              _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.CHANGE_COLOR, tile, TransporterUtils.getColorIndex(TransporterUtils.decrement(tile.color))))));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        renderInventoryText(graphics);
        // Write to info display
        renderTitleText(graphics);
        drawScreenText(graphics, MekanismLang.FILTER_COUNT.translate(getFilterManager().count()), 0, 4);
        drawScreenText(graphics, MekanismLang.SORTER_SINGLE_ITEM.translate(), 0, 19);
        drawScreenText(graphics, OnOff.of(tile.getSingleItem()).getTextComponent(), 14, 32);
        drawScreenText(graphics, MekanismLang.SORTER_ROUND_ROBIN.translate(), 0, 49);
        drawScreenText(graphics, OnOff.of(tile.getRoundRobin()).getTextComponent(), 14, 62);
        drawScreenText(graphics, MekanismLang.SORTER_AUTO_EJECT.translate(), 0, 79);
        drawScreenText(graphics, OnOff.of(tile.getAutoEject()).getTextComponent(), 14, 92);
        drawScreenText(graphics, MekanismLang.SORTER_DEFAULT.translate(), 0, 109);
    }

    @Override
    protected void onClick(@Nullable IFilter<?> filter, int index) {
        if (filter instanceof IItemStackFilter) {
            addWindow(GuiSorterItemStackFilter.edit(this, tile, (SorterItemStackFilter) filter));
        } else if (filter instanceof ITagFilter) {
            addWindow(GuiSorterTagFilter.edit(this, tile, (SorterTagFilter) filter));
        } else if (filter instanceof IModIDFilter) {
            addWindow(GuiSorterModIDFilter.edit(this, tile, (SorterModIDFilter) filter));
        }
    }
}