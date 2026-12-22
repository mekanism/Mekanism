package mekanism.client.gui.element.window.filter.qio;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.window.filter.GuiItemStackFilter;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.qio.filter.QIOItemStackFilter;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import mekanism.common.util.text.BooleanStateDisplay.OnOff;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;

public class GuiQIOItemStackFilter extends GuiItemStackFilter<QIOItemStackFilter, TileEntityQIOFilterHandler> implements GuiQIOFilterHelper {

    public static GuiQIOItemStackFilter create(IGuiWrapper gui, TileEntityQIOFilterHandler tile) {
        return new GuiQIOItemStackFilter(gui, (gui.getImageWidth() - 185) / 2, 15, tile, null);
    }

    public static GuiQIOItemStackFilter edit(IGuiWrapper gui, TileEntityQIOFilterHandler tile, QIOItemStackFilter filter) {
        return new GuiQIOItemStackFilter(gui, (gui.getImageWidth() - 185) / 2, 15, tile, filter);
    }

    private GuiQIOItemStackFilter(IGuiWrapper gui, int x, int y, TileEntityQIOFilterHandler tile, @Nullable QIOItemStackFilter origFilter) {
        super(gui, x, y, 185, 90, tile, origFilter);
    }

    @Override
    protected int getLeftButtonX() {
        return getRelativeX() + 29;
    }

    @Override
    protected void init() {
        super.init();
        addChild(MekanismButton.iconBuilder(gui(), _ -> filter.fuzzyMode = !filter.fuzzyMode)
              .squareBounds(getRelativeX() + 148, getRelativeY() + 18, 11)
              .icon(Mekanism.rl("button/fuzzy"))
              .tooltip(MekanismLang.FUZZY_MODE)
              .build());
    }

    @Override
    protected QIOItemStackFilter createNewFilter() {
        return new QIOItemStackFilter();
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        drawScrollingString(graphics, OnOff.of(filter.fuzzyMode).getTextComponent(), getX() + 159, getY() + 20, TextAlignment.LEFT, titleTextColor(), width - 161, 2, false);
    }
}