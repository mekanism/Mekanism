package mekanism.client.gui.element.window;

import java.util.Optional;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.recipe_book.VirtualRecipeBookComponent;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerIngredientHelper;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.SelectedWindowData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.renderer.Rect2i;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: AbstractRecipeBookScreen has a lot of input overrides now, we should make sure we can handle them for things like repeat last recipe
public class GuiRecipeBookWindow extends GuiWindow implements IRecipeViewerIngredientHelper {

    private static final int Y_OFFSET = 10;
    //Account for the width of the tabs
    public static final int WIDTH_WITH_TABS = RecipeBookComponent.IMAGE_WIDTH + 30;
    public static final int HEIGHT = RecipeBookComponent.IMAGE_HEIGHT + Y_OFFSET;

    private final VirtualRecipeBookComponent<?> recipeBook;
    private final boolean isPrecisionSawmill;

    public GuiRecipeBookWindow(IGuiWrapper gui, int x, int y, VirtualRecipeBookComponent<?> recipeBook, boolean isPrecisionSawmill, SelectedWindowData windowData) {
        this.isPrecisionSawmill = isPrecisionSawmill;
        super(gui, x, y, RecipeBookComponent.IMAGE_WIDTH, HEIGHT, windowData);
        interactionStrategy = InteractionStrategy.ALL;
        this.recipeBook = recipeBook;
        if (!isPinned() && this.recipeBook.isVisibleAccordingToBookData()) {
            //Ensure we are marked as pinned (this has to happen before we adopt the position as that sets it to being visible)
            togglePinned();
        }
        this.recipeBook.adoptPosition(getX(), getY() + Y_OFFSET);
    }

    @Override
    protected boolean canPin() {
        return true;
    }

    @Override
    public void resize(int prevLeft, int prevTop, int left, int top) {
        super.resize(prevLeft, prevTop, left, top);
        recipeBook.move(left - prevLeft, top - prevTop);
    }

    @Override
    public void move(int changeX, int changeY) {
        super.move(changeX, changeY);
        recipeBook.move(changeX, changeY);
    }

    @Override
    public void renderForeground(GuiGraphicsExtractor graphics) {
        super.renderForeground(graphics);
        drawTitleText(graphics, MekanismLang.RECIPE_BOOK.translate(), 5);

        Matrix3x2fStack matrix = graphics.pose();
        matrix.pushMatrix();
        //Translate to the top left before attempting to render the text field as vanilla renders widgets from the top left
        matrix.translate(-getGuiLeft(), -getGuiTop());
        this.recipeBook.extractRenderState(graphics);
        matrix.popMatrix();

        //Note: This normally happens during extractSlots so we don't need to shift it to the top left
        this.recipeBook.extractGhostRecipe(graphics, graphics.mouseX(), graphics.mouseY(), isPrecisionSawmill);
    }

    @Override
    public void close() {
        super.close();
        if (!isPinned()) {//Don't toggle it if it is pinned as then we want it to be staying open
            this.recipeBook.setVisible(false);
        }
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority(NarrationTrigger narrationTrigger) {
        return isVisible() ? this.recipeBook.narrationPriority(narrationTrigger) : NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        super.updateWidgetNarration(output);
        this.recipeBook.updateNarration(output);
    }

    @Override
    public boolean mouseClickedPre(MouseButtonEvent event, boolean isDoubleClick) {
        if (isMouseOverCheckWindows(event.x(), event.y())) {
            if (minecraft.options.keyRepeatRecipeOrTrade.matchesMouse(event) && this.recipeBook.tryRepeatLastRecipe(event.hasShiftDown())) {
                return true;
            } else if (this.recipeBook.mouseClicked(event, isDoubleClick)) {
                setFocused(this.recipeBook);
                return true;
            }
        }
        return super.mouseClickedPre(event, isDoubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.recipeBook.isVisible() && !minecraft.player.isSpectator()) {
            if (minecraft.options.keyChat.matches(event) && this.recipeBook.focusSearchBox()) {
                setFocused(this.recipeBook);
                return true;
            }
        }
        if (minecraft.options.keyRepeatRecipeOrTrade.matches(event) && !this.recipeBook.capturesInput() && recipeBook.tryRepeatLastRecipe(event.hasShiftDown())) {
            return true;
        }
        return this.recipeBook.keyPressed(event) || super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return this.recipeBook.keyReleased(event) || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return this.recipeBook.charTyped(event) || super.charTyped(event);
    }

    @Override
    public boolean preeditUpdated(@Nullable PreeditEvent event) {
        return this.recipeBook.preeditUpdated(event) || super.preeditUpdated(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return this.recipeBook.mouseDragged(event, dx, dy) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return super.isMouseOver(mouseX, mouseY) || this.recipeBook.isMouseOverTab(mouseX, mouseY);
    }

    @Override
    public void tick() {
        super.tick();
        this.recipeBook.tick();
    }

    @Override
    public void update(DeltaTracker deltaTracker) {
        super.update(deltaTracker);
        this.recipeBook.update(deltaTracker);
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        return recipeBook.getIngredient(mouseX, mouseY);
    }

    @Override
    public Rect2i getIngredientBounds(double mouseX, double mouseY) {
        return recipeBook.getIngredientBounds(mouseX, mouseY);
    }
}