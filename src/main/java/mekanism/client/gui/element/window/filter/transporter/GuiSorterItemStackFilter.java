package mekanism.client.gui.element.window.filter.transporter;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.text.GuiTextField;
import mekanism.client.gui.element.window.filter.GuiItemStackFilter;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.transporter.SorterItemStackFilter;
import mekanism.common.tile.TileEntityLogisticalSorter;
import mekanism.common.util.text.BooleanStateDisplay.OnOff;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;

public class GuiSorterItemStackFilter extends GuiItemStackFilter<SorterItemStackFilter, TileEntityLogisticalSorter> implements GuiSorterFilterHelper {

    public static GuiSorterItemStackFilter create(IGuiWrapper gui, TileEntityLogisticalSorter tile) {
        return new GuiSorterItemStackFilter(gui, (gui.getImageWidth() - SORTER_FILTER_WIDTH) / 2, 30, tile, null);
    }

    public static GuiSorterItemStackFilter edit(IGuiWrapper gui, TileEntityLogisticalSorter tile, SorterItemStackFilter filter) {
        return new GuiSorterItemStackFilter(gui, (gui.getImageWidth() - SORTER_FILTER_WIDTH) / 2, 30, tile, filter);
    }

    @Nullable
    private GuiTextField minField;
    @Nullable
    private GuiTextField maxField;

    private GuiSorterItemStackFilter(IGuiWrapper gui, int x, int y, TileEntityLogisticalSorter tile, @Nullable SorterItemStackFilter origFilter) {
        super(gui, x, y, SORTER_FILTER_WIDTH, 90, tile, origFilter);
    }

    @Override
    protected int getLeftButtonX() {
        return getRelativeX() + 24;
    }

    @Override
    protected void init() {
        super.init();
        addSorterDefaults(gui(), getSlotOffset(), this::addChild, (min, max) -> {
            minField = min;
            maxField = max;
        });
        addChild(MekanismButton.iconBuilder(gui(), _ -> filter.fuzzyMode = !filter.fuzzyMode)
              .squareBounds(getRelativeX() + 148, getRelativeY() + 68, 11)
              .icon(Mekanism.rl("button/fuzzy"))
              .tooltip(MekanismLang.FUZZY_MODE)
              .build());
    }

    @Override
    protected void validateAndSave() {
        validateAndSaveSorterFilter(this, minField, maxField);
    }

    @Override
    protected SorterItemStackFilter createNewFilter() {
        return new SorterItemStackFilter();
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        extractSorterRenderState(graphics);
        drawScrollingString(graphics, OnOff.of(filter.fuzzyMode).getTextComponent(), getX() + 159, getY() + 71, TextAlignment.LEFT, titleTextColor(), width - 159, 2, false);
    }

    @Override
    public boolean isSingleItem() {
        return tile.getSingleItem();
    }
}