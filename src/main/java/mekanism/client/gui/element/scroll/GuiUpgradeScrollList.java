package mekanism.client.gui.element.scroll;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mekanism.api.upgrade.IUpgradeHelper;
import mekanism.api.upgrade.Upgrade;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElementHolder;
import mekanism.client.gui.element.PersistentWidget;
import mekanism.common.tile.component.TileComponentUpgrade;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class GuiUpgradeScrollList extends GuiInstallableScrollList<Holder<Upgrade>> {

    private final Map<Holder<Upgrade>, Tooltip> tooltips = new HashMap<>();
    private final TileComponentUpgrade component;
    private final Runnable onSelectionChange;

    public GuiUpgradeScrollList(IGuiWrapper gui, int x, int y, int height, TileComponentUpgrade component, Runnable onSelectionChange) {
        super(gui, x, y, 108, height, GuiElementHolder.HOLDER);
        this.component = component;
        this.onSelectionChange = onSelectionChange;
    }

    @Override
    protected int getMaxElements() {
        return component.getInstalledTypes().size();
    }

    @Override
    protected void setSelected(@Nullable Holder<Upgrade> newSelection) {
        if (selectedType != newSelection) {
            selectedType = newSelection;
            onSelectionChange.run();
        }
    }

    @Override
    protected List<Holder<Upgrade>> getCurrentInstalled() {
        return new ArrayList<>(component.getInstalledTypes());
    }

    @Override
    protected void drawName(GuiGraphicsExtractor graphics, Holder<Upgrade> upgrade, int y) {
        drawNameText(graphics, y, upgrade.value().displayName(), titleTextColor(), 1F);
    }

    @Override
    protected ItemStack getRenderStack(Holder<Upgrade> upgrade) {
        return IUpgradeHelper.INSTANCE.asStack(upgrade);
    }

    @Override
    protected int getColor(Holder<Upgrade> upgrade) {
        return upgrade.value().argb();
    }

    @Override
    protected void updateTooltip() {
        if (hoveredIndex >= 0 && hoveredIndex < getFocusedElements()) {
            int index = getCurrentSelection() + hoveredIndex;
            List<Holder<Upgrade>> currentInstalled = getCurrentInstalled();
            if (index < currentInstalled.size()) {
                cachedTooltipRect = new ScreenRectangle(getX() + 1, getY() + 1 + elementHeight * hoveredIndex, barXShift - 2, elementHeight);
                setTooltip(tooltips.computeIfAbsent(currentInstalled.get(index), u -> Tooltip.create(u.value().description())));
                return;
            }
        }
        cachedTooltipRect = null;
        clearTooltip();
    }

    @Override
    public void renderElements(GuiGraphicsExtractor graphics) {
        //Draw elements
        Holder<Upgrade> selection = getSelection();
        if (selection != null && component.getUpgrades(selection) == 0) {
            clearSelection();
        }
        super.renderElements(graphics);
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        super.syncFrom(oldWidget);
        GuiUpgradeScrollList old = (GuiUpgradeScrollList) oldWidget;
        selectedType = old.selectedType;
        //Ensure that it knows about there being a selection
        onSelectionChange.run();
    }
}