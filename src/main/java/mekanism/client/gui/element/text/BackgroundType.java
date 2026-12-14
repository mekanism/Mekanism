package mekanism.client.gui.element.text;

import java.util.function.BiConsumer;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.element.GuiElementHolder;
import mekanism.client.gui.element.GuiInnerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;

public enum BackgroundType {
    INNER_SCREEN((field, graphics) -> graphics.blitSprite(GuiPipeline.TEXTURED, GuiInnerScreen.SCREEN, field.getX() - 1, field.getY() - 1, field.getWidth() + 2, field.getHeight() + 2)),
    ELEMENT_HOLDER((field, graphics) -> graphics.blitSprite(GuiPipeline.TEXTURED, GuiElementHolder.HOLDER, field.getX() - 1, field.getY() - 1, field.getWidth() + 2, field.getHeight() + 2)),
    DEFAULT((field, graphics) -> {
        GuiUtils.fill(graphics, field.getX() - 1, field.getY() - 1, field.getWidth() + 2, field.getHeight() + 2, GuiTextField.DEFAULT_BORDER_COLOR);
        GuiUtils.fill(graphics, field.getX(), field.getY(), field.getWidth(), field.getHeight(), GuiTextField.DEFAULT_BACKGROUND_COLOR);
    }),
    DIGITAL((field, graphics) -> {
        GuiUtils.fill(graphics, field.getX() - 1, field.getY() - 1, field.getWidth() + 2, field.getHeight() + 2, field.isTextFieldFocused() ? GuiTextField.SCREEN_COLOR.getAsInt() : GuiTextField.DARK_SCREEN_COLOR.getAsInt());
        GuiUtils.fill(graphics, field.getX(), field.getY(), field.getWidth(), field.getHeight(), GuiTextField.DEFAULT_BACKGROUND_COLOR);
    }),
    NONE((_, _) -> {
    });

    private final BiConsumer<GuiTextField, GuiGraphicsExtractor> renderFunction;

    BackgroundType(BiConsumer<GuiTextField, GuiGraphicsExtractor> renderFunction) {
        this.renderFunction = renderFunction;
    }

    public void render(GuiTextField field, GuiGraphicsExtractor graphics) {
        renderFunction.accept(field, graphics);
    }
}