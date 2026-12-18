package mekanism.client.gui.element;

import java.util.function.IntConsumer;
import java.util.function.Supplier;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.GuiColorWindow;
import mekanism.common.MekanismLang;
import mekanism.common.lib.Color;
import mekanism.common.util.text.TextUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;

public class GuiColorPickerSlot extends GuiElement {

    private final Supplier<Color> supplier;
    private final IntConsumer consumer;
    private final boolean handlesAlpha;

    @Nullable
    private Tooltip lastTooltip = null;
    @Nullable
    private Color lastColor = null;


    public GuiColorPickerSlot(IGuiWrapper gui, int x, int y, boolean handlesAlpha, Supplier<Color> supplier, IntConsumer consumer) {
        super(gui, x, y, 18, 18);
        this.handlesAlpha = handlesAlpha;
        this.supplier = supplier;
        this.consumer = consumer;
    }

    @Override
    protected void updateTooltip() {
        Color color = supplier.get();
        if (!color.equals(lastColor)) {
            lastColor = color;
            lastTooltip = Tooltip.create(MekanismLang.GENERIC_HEX.translateColored(EnumColor.GRAY, TextUtils.hex(false, 3, color.rgb())));
        }
        setTooltip(lastTooltip);
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiElementHolder.HOLDER, getX(), getY(), getWidth(), getHeight());
        GuiUtils.fill(graphics, getX() + 1, getY() + 1, width - 2, height - 2, supplier.get().argb());
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        gui().addWindow(new GuiColorWindow(gui(), (getGuiWidth() - 160) / 2, (getGuiHeight() - 120) / 2, handlesAlpha, supplier.get(), consumer));
    }

    @Override
    protected boolean isValidLeaf() {
        return true;
    }
}
