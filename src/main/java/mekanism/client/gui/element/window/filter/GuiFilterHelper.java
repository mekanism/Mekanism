package mekanism.client.gui.element.window.filter;

import mekanism.client.gui.element.moveable.IMoveableWidget;
import mekanism.common.content.filter.IFilter;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.ITileFilterHolder;
import net.minecraft.client.gui.components.AbstractWidget;
import org.jspecify.annotations.Nullable;

public interface GuiFilterHelper<TILE extends TileEntityMekanism & ITileFilterHolder<?>> extends IMoveableWidget {

    @Nullable
    GuiFilterSelect<TILE> getFilterSelect(TILE tile);

    default boolean hasFilterSelect() {
        return true;
    }

    IFilter<?> getFilter();

    int getScreenWidth();

    interface ChildAdder {

        <ELEMENT extends AbstractWidget & IMoveableWidget> ELEMENT addChild(ELEMENT element);
    }
}