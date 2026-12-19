package mekanism.client.recipe_viewer.interfaces;

import mekanism.client.gui.element.MekanismWidget;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.client.recipe_viewer.type.RecipeViewerRecipeType;
import mekanism.common.recipe.lookup.IRecipeLookupHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jspecify.annotations.Nullable;

public interface IRecipeViewerRecipeArea<WIDGET extends MekanismWidget> extends GuiEventListener {

    /// @return null if not an active recipe area, otherwise the category
    IRecipeViewerRecipeType<?> @Nullable [] getRecipeCategories();

    default boolean isRecipeViewerAreaActive() {
        return true;
    }

    WIDGET recipeViewerCategories(IRecipeViewerRecipeType<?>... recipeCategories);

    default WIDGET recipeViewerCategory(IRecipeLookupHandler<?> recipeLookup) {
        IRecipeViewerRecipeType<?> recipeType = recipeLookup.recipeViewerType();
        if (recipeType != null) {
            return recipeViewerCategories(recipeType);
        }
        return (WIDGET) this;
    }

    default WIDGET recipeViewerCrafting() {
        return recipeViewerCategories(RecipeViewerRecipeType.VANILLA_CRAFTING);
    }

    default boolean isMouseOverRecipeViewerArea(double mouseX, double mouseY) {
        return isMouseOver(mouseX, mouseY);
    }
}