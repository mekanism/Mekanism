package mekanism.client.gui.element.window;

import java.util.function.Supplier;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class GuiConfirmationDialog extends GuiWindow {

    private static final int PADDING = 5;

    private final WrappedTextRenderer wrappedTextRenderer;

    private GuiConfirmationDialog(IGuiWrapper gui, int x, int y, int width, int height, ReplaceableWrappedTextRenderer renderer, Runnable onConfirm, DialogType type) {
        super(gui, x, y, width, height, WindowType.CONFIRMATION);
        this.wrappedTextRenderer = renderer.replaceFont(this);
        active = true;

        addChild(MekanismButton.builder(gui, MekanismLang.BUTTON_CANCEL, this::close)
              .bounds(getRelativeX() + width / 2 - 51, getRelativeBottom() - 24, 50, 18)
              .build());
        addChild(MekanismButton.builder(gui, MekanismLang.BUTTON_CONFIRM, _ -> {
                  onConfirm.run();
                  close();
              })
              .bounds(getRelativeX() + width / 2 + 1, getRelativeBottom() - 24, 50, 18)
              .blitColor(type.getColorSupplier())
              .build());
    }

    public static void show(IGuiWrapper gui, Component title, Runnable onConfirm, DialogType type) {
        int width = 140;
        ReplaceableWrappedTextRenderer renderer = new ReplaceableWrappedTextRenderer(gui, width, title);
        int height = 33 + renderer.getRequiredHeight(width - 2 * PADDING);
        gui.addWindow(new GuiConfirmationDialog(gui, (gui.getImageWidth() - width) / 2, (gui.getImageHeight() - height) / 2, width, height, renderer, onConfirm, type));
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        wrappedTextRenderer.render(graphics, getX() + PADDING, getY() + 6, width - 2 * PADDING, TextAlignment.CENTER, titleTextColor());
    }

    @Override
    protected boolean isFocusOverlay() {
        return true;
    }

    public enum DialogType {
        NORMAL(() -> null),
        DANGER(() -> EnumColor.RED);

        private final Supplier<@Nullable EnumColor> colorSupplier;

        DialogType(Supplier<@Nullable EnumColor> colorSupplier) {
            this.colorSupplier = colorSupplier;
        }

        public Supplier<@Nullable EnumColor> getColorSupplier() {
            return colorSupplier;
        }
    }
}
