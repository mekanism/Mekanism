package mekanism.client.gui.element.tab;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.MekanismWidget;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.warning.IWarningTracker;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class GuiWarningTab extends MekanismWidget implements Updatable {

    private static final Identifier WARNING_LEFT = Mekanism.rl("tab/warning_info_left");
    private static final Identifier WARNING_RIGHT = Mekanism.rl("tab/warning_info_right");

    private final IWarningTracker warningTracker;
    private final boolean left;
    private List<Component> lastInfo = Collections.emptyList();
    @Nullable
    private Tooltip lastTooltip;

    public GuiWarningTab(IGuiWrapper gui, IWarningTracker warningTracker, boolean left) {
        this.left = left;
        this.warningTracker = warningTracker;
        super(gui, left ? -26 : gui.getImageWidth(), 109, 26, 26);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, left ? WARNING_LEFT : WARNING_RIGHT, getX(), getY(), getWidth(), getHeight());
    }

    @Override
    public void update(DeltaTracker deltaTracker) {
        //Ensure the visibility of the warning tab is correct based on if we have any warnings to display
        setVisible(warningTracker.hasWarning());
    }

    @Override
    protected void updateTooltip() {
        //Note: We don't need to check if there are any warnings or not as if there aren't the warning tab goes away
        List<Component> info = new ArrayList<>();
        info.add(MekanismLang.ISSUES.translateColored(EnumColor.YELLOW));
        info.addAll(warningTracker.getWarnings());
        if (!info.equals(lastInfo)) {
            lastInfo = info;
            lastTooltip = TooltipUtils.create(info);
        }
        setTooltip(lastTooltip);
    }
}