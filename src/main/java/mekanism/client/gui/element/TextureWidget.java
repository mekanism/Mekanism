package mekanism.client.gui.element;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerRecipeArea;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.Mekanism;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class TextureWidget extends MekanismWidget implements IRecipeViewerRecipeArea<TextureWidget> {

    private static final Identifier DOWN_ARROW = Mekanism.rl("arrow/down");
    private static final Identifier UP_ARROW = Mekanism.rl("arrow/up");
    private static final Identifier RIGHT_ARROW = Mekanism.rl("arrow/right");

    public static TextureWidget textureOnly(Identifier texture, IGuiWrapper gui, int x, int y, int width, int height) {
        return new TextureWidget(texture, gui, x, y, width, height);
    }

    public static TextureWidget upArrow(IGuiWrapper gui, int x, int y) {
        return textureOnly(UP_ARROW, gui, x, y, 8, 10);
    }

    public static TextureWidget downArrow(IGuiWrapper gui, int x, int y) {
        return textureOnly(DOWN_ARROW, gui, x, y, 8, 9);
    }

    public static TextureWidget rightArrow(IGuiWrapper gui, int x, int y) {
        return textureOnly(RIGHT_ARROW, gui, x, y, 22, 15);
    }

    private final Identifier resource;

    private IRecipeViewerRecipeType<?> @Nullable [] recipeCategories;

    private TextureWidget(Identifier resource, IGuiWrapper gui, int x, int y, int width, int height) {
        this.resource = resource;
        super(gui, x, y, width, height);
        this.active = false;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, resource, getX(), getY(), getWidth(), getHeight());
    }

    @Override
    public TextureWidget recipeViewerCategories(IRecipeViewerRecipeType<?>... recipeCategories) {
        this.recipeCategories = recipeCategories;
        return this;
    }

    @Override
    public IRecipeViewerRecipeType<?> @Nullable [] getRecipeCategories() {
        return recipeCategories;
    }
}