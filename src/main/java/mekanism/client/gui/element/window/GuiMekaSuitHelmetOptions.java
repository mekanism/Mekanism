package mekanism.client.gui.element.window;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiColorPickerSlot;
import mekanism.client.gui.element.GuiScreenSwitch;
import mekanism.client.gui.element.GuiSlider;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.gear.HUDElement.HUDColor;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuiMekaSuitHelmetOptions extends GuiWindow {

    public GuiMekaSuitHelmetOptions(IGuiWrapper gui, int x, int y) {
        super(gui, x, y, 140, 140, WindowType.MEKA_SUIT_HELMET);
        interactionStrategy = InteractionStrategy.NONE;
        addChild(new GuiColorPickerSlot(gui, getRelativeX() + 12, getRelativeY() + 32, false, HUDColor.REGULAR::getColor, rgb -> {
            MekanismConfig.client.hudColor.set(rgb);
            MekanismConfig.client.save();
        }));
        addChild(new GuiColorPickerSlot(gui, getRelativeX() + 61, getRelativeY() + 32, false, HUDColor.WARNING::getColor, rgb -> {
            MekanismConfig.client.hudWarningColor.set(rgb);
            MekanismConfig.client.save();
        }));
        addChild(new GuiColorPickerSlot(gui, getRelativeX() + 110, getRelativeY() + 32, false, HUDColor.DANGER::getColor, rgb -> {
            MekanismConfig.client.hudDangerColor.set(rgb);
            MekanismConfig.client.save();
        }));

        GuiSlider opacitySlider = addChild(new GuiSlider(gui, getRelativeX() + 10, getRelativeY() + 62, 120, value -> {
            MekanismConfig.client.hudOpacity.set(value);
            MekanismConfig.client.save();
        }));
        opacitySlider.setValue(MekanismConfig.client.hudOpacity.get());

        GuiSlider jitterSlider = addChild(new GuiSlider(gui, getRelativeX() + 10, getRelativeY() + 87, 120, value -> {
            //Jitter is on a scale of [1, 100]
            // so we need to multiply the [0, 1] value by 99 to get it to [0, 99]
            // and then add 1 to shift it to [1, 100]
            MekanismConfig.client.hudJitter.set(99 * value + 1);
            MekanismConfig.client.save();
        }));
        //Jitter is on a scale of [1, 100]
        // so we need to subtract 1 to get it to [0, 99]
        // and then divide by 99 to get it to [0, 1]
        jitterSlider.setValue((MekanismConfig.client.hudJitter.get() - 1) / 99);

        addChild(new GuiScreenSwitch(gui, getRelativeX() + 7, getRelativeY() + 112, 126, MekanismLang.COMPASS.translate(), MekanismConfig.client.hudCompassEnabled,
              (_, _, _) -> {
                  MekanismConfig.client.hudCompassEnabled.set(!MekanismConfig.client.hudCompassEnabled.get());
                  MekanismConfig.client.save();
                  return true;
              }));
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);

        int x = getX();
        int y = getY();
        drawTitleText(graphics, MekanismLang.HELMET_OPTIONS.translate(), getX(), getY() + 6);
        drawScrollingString(graphics, MekanismLang.HUD_OVERLAY.translate(), x, y + 20, TextAlignment.LEFT, headingTextColor(), 7, false);

        drawScaledScrollingString(graphics, MekanismLang.DEFAULT.translate(), x + 6, y + 52, TextAlignment.CENTER, subheadingTextColor(), 32, 0, false, 0.8F);
        drawScaledScrollingString(graphics, MekanismLang.WARNING.translate(), x + 55, y + 52, TextAlignment.CENTER, subheadingTextColor(), 32, 0, false, 0.8F);
        drawScaledScrollingString(graphics, MekanismLang.DANGER.translate(), x + 104, y + 52, TextAlignment.CENTER, subheadingTextColor(), 32, 0, false, 0.8F);

        drawScaledScrollingString(graphics, MekanismLang.OPACITY.translate(Math.round(MekanismConfig.client.hudOpacity.get() * 100)), x, y + 75, TextAlignment.CENTER, subheadingTextColor(), 4, false, 0.8F);
        drawScaledScrollingString(graphics, MekanismLang.JITTER.translate((int) MekanismConfig.client.hudJitter.get()), x, y + 100, TextAlignment.CENTER, subheadingTextColor(), 4, false, 0.8F);
    }
}
