package mekanism.client.gui.element.custom;

import java.util.function.Supplier;
import mekanism.api.math.MathUtils;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.bar.GuiBar.IBarInfoHandler;
import mekanism.client.gui.element.bar.GuiDigitalBar;
import mekanism.common.MekanismLang;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.util.text.TextUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class GuiQIOFrequencyDataScreen extends GuiInnerScreen {

    private final Supplier<@Nullable QIOFrequency> frequencySupplier;

    public GuiQIOFrequencyDataScreen(IGuiWrapper gui, int x, int y, int width, int height, Supplier<@Nullable QIOFrequency> frequencySupplier) {
        super(gui, x, y, width, height);
        this.frequencySupplier = frequencySupplier;
        this.active = true;
        addChild(new GuiDigitalBar(gui, new IBarInfoHandler() {
            @Override
            public double getLevel() {
                QIOFrequency freq = frequencySupplier.get();
                return freq == null ? 0 : MathUtils.divideToLevel(freq.getTotalItemCount(), freq.getTotalItemCountCapacity());
            }

            @Nullable
            @Override
            public Component getTooltip(IGuiWrapper gui) {
                QIOFrequency freq = frequencySupplier.get();
                return freq == null ? null : MekanismLang.QIO_ITEMS_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                      TextUtils.format(freq.getTotalItemCount()), TextUtils.format(freq.getTotalItemCountCapacity()));
            }
        }, getRelativeX() + 11, getRelativeY() + 20, 50));
        addChild(new GuiDigitalBar(gui, new IBarInfoHandler() {
            @Override
            public double getLevel() {
                QIOFrequency freq = frequencySupplier.get();
                return freq == null ? 0 : MathUtils.divideToLevel(freq.getTotalItemTypes(true), freq.getTotalItemTypeCapacity());
            }

            @Nullable
            @Override
            public Component getTooltip(IGuiWrapper gui) {
                QIOFrequency freq = frequencySupplier.get();
                return freq == null ? null : MekanismLang.QIO_TYPES_DETAIL.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                      TextUtils.format(freq.getTotalItemTypes(true)), TextUtils.format(freq.getTotalItemTypeCapacity()));
            }
        }, getRelativeX() + 83, getRelativeY() + 20, 50));
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        int x = getX();
        int y = getY();
        QIOFrequency freq = frequencySupplier.get();
        if (freq != null) {
            drawScaledScrollingString(graphics, MekanismLang.FREQUENCY.translate(freq.getName()), x, y + 5, TextAlignment.LEFT, screenTextColor(), 5, false, 0.8F);
        }
        drawScaledScrollingString(graphics, MekanismLang.QIO_ITEMS.translate(), x + 11, y + 32, TextAlignment.CENTER, screenTextColor(), 50, 0, false, 0.8F);
        drawScaledScrollingString(graphics, MekanismLang.QIO_TYPES.translate(), x + 83, y + 32, TextAlignment.CENTER, screenTextColor(), 50, 0, false, 0.8F);
    }
}
