package mekanism.client.gui.element.custom.module;

import mekanism.api.gear.config.ModuleBooleanConfig;
import mekanism.client.gui.element.button.RadioButton;
import mekanism.client.gui.element.scroll.GuiScrollList;
import mekanism.client.render.IFancyFontRenderer.TextAlignment;
import mekanism.common.MekanismLang;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

class BooleanToggle extends MiniElement<Boolean> {

    private static final int RADIO_SIZE = RadioButton.RADIO_SIZE;

    private boolean mouseOverTrue;
    private boolean mouseOverFalse;

    BooleanToggle(GuiModuleScreen parent, ModuleBooleanConfig data, Component description, int xPos, int yPos) {
        super(parent, data, description, xPos, yPos);
    }

    @Override
    protected int getNeededHeight() {
        return 20;
    }

    @Override
    public void update(DeltaTracker deltaTracker, double mouseX, double mouseY, boolean clear) {
        super.update(deltaTracker, mouseX, mouseY, clear);
        if (clear) {
            mouseOverTrue = false;
            mouseOverFalse = false;
        } else {
            mouseOverTrue = mouseOver(mouseX, mouseY, 4, 11, RADIO_SIZE, RADIO_SIZE);
            mouseOverFalse = mouseOver(mouseX, mouseY, 50, 11, RADIO_SIZE, RADIO_SIZE);
        }
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        int textColor = parent.screenTextColor();
        int trueShift = 4 + RADIO_SIZE;
        int falseShift = 50 + RADIO_SIZE;
        drawScaledScrollingString(graphics, description, 0, 0, TextAlignment.LEFT, textColor, parent.getScreenWidth() - GuiScrollList.TEXTURE_WIDTH, 2, false, 0.8F);

        drawRadio(graphics, data.get(), mouseOverTrue, 4, 11, RadioButton.SELECTED);
        drawScaledScrollingString(graphics, MekanismLang.TRUE.translate(), trueShift, 11, TextAlignment.LEFT, textColor, 50 - trueShift, 3, false, 0.8F);

        drawRadio(graphics, !data.get(), mouseOverFalse, 50, 11, RadioButton.NO_SELECTED);
        drawScaledScrollingString(graphics, MekanismLang.FALSE.translate(), falseShift, 11, TextAlignment.LEFT, textColor,
              parent.getScreenWidth() - GuiScrollList.TEXTURE_WIDTH - falseShift, 3, false, 0.8F);
    }

    private void drawRadio(GuiGraphicsExtractor graphics, boolean selected, boolean mouseOver, int relativeX, int relativeY, Identifier selectedTexture) {
        Identifier texture;
        if (selected) {
            texture = selectedTexture;
        } else {
            texture = mouseOver ? RadioButton.HOVERED : RadioButton.BASE;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, texture, getX() + relativeX, getY() + relativeY, RADIO_SIZE, RADIO_SIZE);
    }

    @Override
    protected void click(double mouseX, double mouseY) {
        if (data.get()) {
            if (mouseOver(mouseX, mouseY, 50, 11, RADIO_SIZE, RADIO_SIZE)) {
                setDataFromClick(false);
            }
        } else if (mouseOver(mouseX, mouseY, 4, 11, RADIO_SIZE, RADIO_SIZE)) {
            setDataFromClick(true);
        }
    }

    private void setDataFromClick(boolean value) {
        setData(value);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(value ? MekanismSounds.BEEP_ON : MekanismSounds.BEEP_OFF, 1.0F, 1.0F));
    }
}