package mekanism.client.gui.element.button;

import java.util.function.Consumer;
import java.util.function.Supplier;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.MekanismLang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import org.jspecify.annotations.Nullable;

public class ColorButton extends MekanismButton {

    private static final Tooltip NONE = TooltipUtils.create(MekanismLang.NONE);

    private final Supplier<@Nullable EnumColor> colorSupplier;

    public ColorButton(IGuiWrapper gui, int x, int y, int width, int height, Supplier<@Nullable EnumColor> colorSupplier, Consumer<InputWithModifiers> onPress, Consumer<InputWithModifiers> onRightClick) {
        super(iconBuilder(gui, onPress)
              .onRightClick(onRightClick)
              .bounds(x, y, width, height)
              .tooltip(() -> {
                  EnumColor color = colorSupplier.get();
                  return color == null ? NONE : Tooltip.create(color.getColoredName());
              }));
        this.colorSupplier = colorSupplier;
    }

    @Override
    public void extractDefaultSprite(GuiGraphicsExtractor graphics) {
        //Don't call super as we don't want to have a background
        EnumColor color = colorSupplier.get();
        if (color != null) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), color.getPackedColor());
        }
    }
}