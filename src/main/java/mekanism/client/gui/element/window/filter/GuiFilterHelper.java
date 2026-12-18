package mekanism.client.gui.element.window.filter;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.moveable.IMoveableWidget;
import mekanism.common.content.filter.IFilter;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.ITileFilterHolder;
import org.jspecify.annotations.Nullable;

public interface GuiFilterHelper<TILE extends TileEntityMekanism & ITileFilterHolder<?>> extends IMoveableWidget {

    @Nullable
    GuiFilterSelect<TILE> getFilterSelect(IGuiWrapper gui, TILE tile);

    default boolean hasFilterSelect() {
        return true;
    }

    IFilter<?> getFilter();

    int getScreenWidth();
}