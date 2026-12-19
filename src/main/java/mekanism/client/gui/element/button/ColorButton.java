package mekanism.client.gui.element.button;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.MekanismLang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import org.jspecify.annotations.Nullable;

public class ColorButton extends MekanismButton {

    private static final Tooltip NONE = TooltipUtils.create(MekanismLang.NONE);

    private final Map<EnumColor, Tooltip> tooltips = new EnumMap<>(EnumColor.class);
    private final Supplier<@Nullable EnumColor> colorSupplier;

    public ColorButton(IGuiWrapper gui, int x, int y, int width, int height, Supplier<@Nullable EnumColor> colorSupplier, Predicate<InputWithModifiers> onPress, Predicate<InputWithModifiers> onRightClick) {
        super(gui, x, y, width, height, CommonComponents.EMPTY, onPress, onRightClick);
        this.colorSupplier = colorSupplier;
        setButtonBackground(null);
    }

    @Override
    public void extractButtonBackground(GuiGraphicsExtractor graphics) {
        super.extractButtonBackground(graphics);
        EnumColor color = colorSupplier.get();
        if (color != null) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), color.getPackedColor());
        }
    }

    @Override
    protected void updateTooltip() {
        EnumColor color = colorSupplier.get();
        if (color != null) {
            setTooltip(tooltips.computeIfAbsent(color, c -> Tooltip.create(c.getColoredName())));
        } else {
            setTooltip(NONE);
        }
    }
}