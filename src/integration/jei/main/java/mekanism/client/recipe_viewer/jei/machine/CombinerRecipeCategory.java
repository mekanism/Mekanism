package mekanism.client.recipe_viewer.jei.machine;

import mekanism.api.recipes.CombinerRecipe;
import mekanism.client.gui.element.GuiTexturedElement;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.recipe_viewer.RecipeViewerUtils;
import mekanism.client.recipe_viewer.jei.HolderRecipeCategory;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.crafting.RecipeHolder;

public class CombinerRecipeCategory extends HolderRecipeCategory<CombinerRecipe> {

    private final GuiSlot input;
    private final GuiSlot extra;
    private final GuiSlot output;

    public CombinerRecipeCategory(IGuiHelper helper, IRecipeViewerRecipeType<CombinerRecipe> recipeType) {
        super(helper, recipeType);
        addElement(GuiTexturedElement.upArrow(this, 68, 38));
        input = addSlot(SlotType.INPUT, 64, 17);
        extra = addSlot(SlotType.EXTRA, 64, 53);
        output = addSlot(SlotType.OUTPUT, 116, 35);
        addSlot(SlotType.POWER, 39, 35).with(SlotOverlay.POWER);
        addElement(new GuiVerticalPowerBar(this, RecipeViewerUtils.FULL_BAR, 164, 15));
        addSimpleProgress(ProgressType.BAR, 86, 38);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CombinerRecipe> recipeHolder, IFocusGroup focusGroup) {
        CombinerRecipe recipe = recipeHolder.value();
        initItem(builder, RecipeIngredientRole.INPUT, input, recipe.getMainInput().display());
        initItem(builder, RecipeIngredientRole.INPUT, extra, recipe.getExtraInput().display());
        initItem(builder, RecipeIngredientRole.OUTPUT, output, recipe.getOutputDisplay());
    }

    @Override
    protected void addExperienceText(IRecipeExtrasBuilder builder, float experience) {
        setExperienceTextPosition(builder.addCookingExperienceText(experience, 48, 10).setTextAlignment(HorizontalAlignment.RIGHT), 86, 17);
    }
}