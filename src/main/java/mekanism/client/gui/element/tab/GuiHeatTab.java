package mekanism.client.gui.element.tab;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import mekanism.api.IIncrementalEnum;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.MekanismWidget;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class GuiHeatTab extends MekanismWidget {

    private static final Map<TemperatureUnit, Identifier> ICONS = new EnumMap<>(TemperatureUnit.class);
    private final Supplier<List<Component>> infoHandler;

    private List<Component> lastInfo = Collections.emptyList();
    @Nullable
    private Tooltip lastTooltip;

    public GuiHeatTab(IGuiWrapper gui, Supplier<List<Component>> handler) {
        super(gui, -26, 109, 26, 26);
        infoHandler = handler;
    }

    @Override
    protected void updateTooltip() {
        List<Component> info = new ArrayList<>(infoHandler.get());
        info.add(MekanismLang.UNIT.translate(MekanismConfig.local.tempUnit.get()));
        if (!info.equals(lastInfo)) {
            lastInfo = info;
            lastTooltip = TooltipUtils.create(info);
        }
        setTooltip(lastTooltip);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, getResource(), getX(), getY(), getWidth(), getHeight());
    }

    private Identifier getResource() {
        return ICONS.computeIfAbsent(MekanismConfig.local.tempUnit.get(), type -> Mekanism.rl("tab/heat_info_" + type.getTabName()));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.isLeftMouse()) {
            updateTemperatureUnit(IIncrementalEnum::getNext);
        } else if (event.isRightMouse()) {
            updateTemperatureUnit(IIncrementalEnum::getPrevious);
        }
    }

    @Override
    public boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return buttonInfo.isLeftMouse() || buttonInfo.isRightMouse();
    }

    private void updateTemperatureUnit(UnaryOperator<TemperatureUnit> converter) {
        TemperatureUnit current = MekanismConfig.local.tempUnit.get();
        TemperatureUnit updated = converter.apply(current);
        if (current != updated) {//Should always be true but validate it
            MekanismConfig.local.tempUnit.set(updated);
            MekanismConfig.local.save();
        }
    }
}