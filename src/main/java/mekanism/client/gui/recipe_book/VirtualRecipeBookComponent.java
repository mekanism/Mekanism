package mekanism.client.gui.recipe_book;

import java.util.List;
import java.util.Optional;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerIngredientHelper;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.neoforged.neoforge.client.recipebook.RecipeOverlayButtonCreator;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: Double check nothing changed that might have broken this, the overlay, or the ghost slots
//TODO - 26.4: Clean up access necessary ATs
public abstract class VirtualRecipeBookComponent<MENU extends RecipeBookMenu> extends RecipeBookComponent<MENU> implements IRecipeViewerIngredientHelper {

    private boolean initializing;
    private int x;
    private int y;

    public VirtualRecipeBookComponent(MENU menu, List<RecipeBookComponent.TabInfo> tabInfos, @Nullable RecipeOverlayButtonCreator overlayButtonCreator) {
        super(menu, tabInfos, MekanismRecipeButton::new, overlayButtonCreator);
    }

    @Override
    protected boolean isCraftingSlot(Slot slot) {
        return slot instanceof InventoryContainerSlot inventorySlot && inventorySlot.isRecipeCraftingSlot();
    }

    @Override
    protected MekanismRecipeBookTabButton.Builder createTabButton(TabManager tabManager, RecipeBookComponent.TabInfo tabInfo, WidgetSprites tabSprites) {
        return new MekanismRecipeBookTabButton.Builder(tabManager, tabInfo, tabSprites);
    }

    protected void clearGhostValues() {
        this.ghostSlots.clear();
    }

    @Override
    public void fillGhostRecipe(RecipeDisplay recipe) {
        clearGhostValues();
        super.fillGhostRecipe(recipe);
    }

    @Override
    public void slotClicked(@Nullable SlotWidget slotWidget) {
        if (slotWidget != null && this.isCraftingSlot(slotWidget.slot())) {
            clearGhostValues();
            super.slotClicked(slotWidget);
        }
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    protected void initVisuals() {
        initializing = true;
        super.initVisuals();
    }

    @Override
    public void setPosition(int x, int y) {
        if (initializing) {
            initializing = false;
        } else {
            super.setPosition(x, y);
        }
    }

    @Override
    protected void tryPlaceRecipe(RecipeCollection recipeCollection, RecipeDisplayId recipe, boolean useMaxItems) {
        if (recipeCollection.isCraftable(recipe) || !recipe.equals(this.lastPlacedRecipe)) {
            clearGhostValues();
            super.tryPlaceRecipe(recipeCollection, recipe, useMaxItems);
        }
    }

    public boolean isMouseOverTab(double mouseX, double mouseY) {
        return tabBar != null && tabBar.isMouseOver(mouseX, mouseY);
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        //TODO - 26.4: Re-evaluate this getOpener check
        if (this.minecraft.gui.screen() != null && this.overlay.getOpener() instanceof MekanismRecipeButton recipeButton && !this.overlay.isVisible()) {
            return recipeButton.getIngredient(mouseX, mouseY);
        }
        return Optional.empty();
    }

    @Override
    public Rect2i getIngredientBounds(double mouseX, double mouseY) {
        //TODO - 26.4: Re-evaluate this getOpener check
        if (this.minecraft.gui.screen() != null && this.overlay.getOpener() instanceof MekanismRecipeButton recipeButton && !this.overlay.isVisible()) {
            return recipeButton.getIngredientBounds(mouseX, mouseY);
        }
        //Note: This should never be the case as we validated we had an ingredient but if it is just return the entire gui portion
        return new Rect2i(x, y, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    public void init(Minecraft minecraft) {
        init(0, 0, minecraft);
    }

    public void adoptPosition(int x, int y) {
        this.x = x;
        this.y = y;
        setVisible(true);
    }

    //TODO - 26.4: Should we implement IMoveableWidget?
    public void move(int changeX, int changeY) {
        x += changeX;
        y += changeY;

        //TODO - 26.4: Should we just call initVisuals?
        if (magnifierIconPlacement != null) {
            magnifierIconPlacement = new ScreenRectangle(new ScreenPosition(
                  magnifierIconPlacement.left() + changeX,
                  magnifierIconPlacement.top() + changeY
            ), magnifierIconPlacement.width(), magnifierIconPlacement.height());
        }
        recipeBookPage.init(minecraft);
        recipeBookPage.updateArrowButtons();
        for (AbstractWidget child : this.children) {
            if (child.isVisible()) {
                child.setPosition(child.getX() + changeX, child.getY() + changeY);
            }
        }
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //Copy of super but only renders a smaller part of the background so that it doesn't render the hard outside borders, and so it makes use of the origin methods
        int offset = 7;
        //Modified call to include an offset so that the full texture doesn't get rendered
        graphics.blit(GuiPipeline.TEXTURED, RECIPE_BOOK_LOCATION, getX() + offset, getY() + offset, 1 + offset, 1 + offset,
              IMAGE_WIDTH - 2 * offset, IMAGE_HEIGHT - 2 * offset, 256, 256);
        if (this.overlay.isVisible()) {
            graphics.extractWithoutMouse(() -> this.children.forEach(child -> child.extractRenderState(graphics)));
        } else {
            this.children.forEach(child -> child.extractRenderState(graphics));
        }
        graphics.nextStratum();
        this.overlay.extractRenderState(graphics);
    }
}