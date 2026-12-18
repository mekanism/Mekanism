package mekanism.client.gui.element;

import java.util.function.DoubleConsumer;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GuiSlider extends GuiElement {

    private static final Identifier SLIDER = Mekanism.rl("slider/smooth");

    private final DoubleConsumer callback;

    private double value;

    public GuiSlider(IGuiWrapper gui, int x, int y, int width, DoubleConsumer callback) {
        super(gui, x, y, width, 12);
        this.callback = callback;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        GuiUtils.fill(graphics, getX() + 2, getY() + 3, width - 4, 6, 0xFF555555);
        int posX = (int) (value * (width - 6));
        graphics.blitSprite(GuiPipeline.TEXTURED, SLIDER, getX() + posX, getY(), 7, height);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        super.onClick(event, isDoubleClick);
        set(event.x());
        setDragging(true);
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        super.onDrag(event, deltaX, deltaY);
        if (isDragging()) {
            set(event.x());
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }
        double shift;
        if (isPreviousButton(event) && value > 0) {
            shift = -0.01;
        } else if (isNextButton(event) && value < 1) {
            shift = 0.01;
        } else {
            return false;
        }
        value = Math.clamp(value + shift, 0, 1);
        callback.accept(value);
        return true;
    }

    private void set(double mouseX) {
        double oldValue = value;
        value = Math.clamp((mouseX - getX() - 2) / (width - 6), 0, 1);
        if (!Mth.equal(value, oldValue)) {
            callback.accept(value);
        }
    }

    private boolean isPreviousButton(InputWithModifiers key) {
        return key.isUp() || key.isLeft();
    }

    private boolean isNextButton(InputWithModifiers key) {
        return key.isDown() || key.isRight();
    }

    @Override
    protected boolean isValidLeaf() {
        return true;
    }
}
