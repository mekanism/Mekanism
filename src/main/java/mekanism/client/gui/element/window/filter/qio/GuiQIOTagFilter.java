package mekanism.client.gui.element.window.filter.qio;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.filter.GuiTagFilter;
import mekanism.common.content.qio.filter.QIOTagFilter;
import mekanism.common.tile.qio.TileEntityQIOFilterHandler;
import org.jspecify.annotations.Nullable;

public class GuiQIOTagFilter extends GuiTagFilter<QIOTagFilter, TileEntityQIOFilterHandler> implements GuiQIOFilterHelper {

    public static GuiQIOTagFilter create(IGuiWrapper gui, TileEntityQIOFilterHandler tile) {
        return new GuiQIOTagFilter(gui, tile, null);
    }

    public static GuiQIOTagFilter edit(IGuiWrapper gui, TileEntityQIOFilterHandler tile, QIOTagFilter filter) {
        return new GuiQIOTagFilter(gui, tile, filter);
    }

    private GuiQIOTagFilter(IGuiWrapper gui, TileEntityQIOFilterHandler tile, @Nullable QIOTagFilter origFilter) {
        super(gui, 152, 90, tile, origFilter);
    }

    @Override
    protected QIOTagFilter createNewFilter() {
        return new QIOTagFilter();
    }
}