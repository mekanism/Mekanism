package mekanism.client.recipe_viewer.jei.machine;

import mekanism.api.recipes.ItemStackToEnergyRecipe;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiEnergyGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.recipe_viewer.jei.HolderRecipeCategory;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.MekanismLang;
import mekanism.common.tile.component.config.DataType;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class ItemStackToEnergyRecipeCategory extends HolderRecipeCategory<ItemStackToEnergyRecipe> {

    private static final String INPUT = "input";

    private final GuiEnergyGauge gauge;
    private final GuiSlot input;

    public ItemStackToEnergyRecipeCategory(IGuiHelper helper, IRecipeViewerRecipeType<ItemStackToEnergyRecipe> recipeType) {
        super(helper, recipeType);
        gauge = addElement(GuiEnergyGauge.getDummy(GaugeType.STANDARD.with(DataType.OUTPUT), this, 133, 13));
        input = addSlot(SlotType.INPUT, 26, 36);
        addConstantProgress(ProgressType.LARGE_RIGHT, 64, 40);
    }

    @Override
    protected void addExperienceText(IRecipeExtrasBuilder builder, float experience) {
        setExperienceTextPosition(builder.addCookingExperienceText(experience, ProgressType.LARGE_RIGHT.getWidth(), 10).setTextAlignment(HorizontalAlignment.CENTER), 64, 30);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ItemStackToEnergyRecipe> recipeHolder, IFocusGroup focusGroup) {
        initItem(builder, RecipeIngredientRole.INPUT, input, recipeHolder.value().getInput().display())
              .setSlotName(INPUT);
    }

    @Override
    protected void renderElements(RecipeHolder<ItemStackToEnergyRecipe> recipeHolder, IRecipeSlotsView recipeSlotView, GuiGraphicsExtractor guiGraphics, int x, int y) {
        super.renderElements(recipeHolder, recipeSlotView, guiGraphics, x, y);
        if (getOutputEnergy(recipeHolder, recipeSlotView) > 0) {
            //Manually draw the contents of the recipe
            gauge.renderContents(guiGraphics);
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<ItemStackToEnergyRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (gauge.isMouseOver(mouseX, mouseY)) {
            int energy = getOutputEnergy(recipeHolder, recipeSlotsView);
            if (energy > 0) {
                //Manually add the tooltip showing the amounts if the mouse is over the energy gauge
                tooltip.add(energyDisplayOf(energy).getTextComponent());
                if (Minecraft.getInstance().options.advancedItemTooltips || Minecraft.getInstance().hasShiftDown()) {
                    tooltip.add(TextComponentUtil.build(ChatFormatting.DARK_GRAY, MekanismLang.JEI_RECIPE_ID.translate(recipeHolder.id())));
                }
            }
        }
    }

    private int getOutputEnergy(RecipeHolder<ItemStackToEnergyRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView) {
        ItemStack displayedIngredient = getDisplayedStack(recipeSlotsView, INPUT, VanillaTypes.ITEM_STACK, ItemStack.EMPTY);
        if (displayedIngredient.isEmpty()) {
            //Shouldn't happen but if it does just return no energy known so nothing will really show
            return 0;
        }
        return recipeHolder.value().getOutput(displayedIngredient);
    }
}