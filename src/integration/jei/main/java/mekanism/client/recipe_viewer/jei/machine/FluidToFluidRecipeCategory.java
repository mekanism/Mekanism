package mekanism.client.recipe_viewer.jei.machine;

import java.util.List;
import mekanism.api.heat.HeatAPI;
import mekanism.api.recipes.FluidToFluidRecipe;
import mekanism.api.recipes.book.MekanismBookCategory;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.GuiTexturedElement;
import mekanism.client.gui.element.bar.GuiHorizontalRateBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.gauge.GuiGauge;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.recipe_viewer.RecipeViewerUtils;
import mekanism.client.recipe_viewer.jei.HolderRecipeCategory;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.MekanismLang;
import mekanism.common.content.evaporation.EvaporationMultiblockData;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public class FluidToFluidRecipeCategory<BOOK_CATEGORY extends MekanismBookCategory, BOOK_INFO extends Recipe.BookInfo<BOOK_CATEGORY>>
      extends HolderRecipeCategory<FluidToFluidRecipe<BOOK_CATEGORY, BOOK_INFO>> {

    private final GuiGauge<?> input;
    private final GuiGauge<?> output;

    public FluidToFluidRecipeCategory(IGuiHelper helper, IRecipeViewerRecipeType<FluidToFluidRecipe<BOOK_CATEGORY, BOOK_INFO>> recipeType) {
        super(helper, recipeType);
        //Note: All these elements except for the inputs are in slightly different x positions than in the normal GUI so that they fit properly in JEI
        addElement(new GuiInnerScreen(this, 48, 19, 86, 40, () -> List.of(
              MekanismLang.MULTIBLOCK_FORMED.translate(), MekanismLang.EVAPORATION_HEIGHT.translate(EvaporationMultiblockData.MAX_HEIGHT),
              MekanismLang.TEMPERATURE.translate(MekanismUtils.getTemperatureDisplay(HeatAPI.AMBIENT_TEMP, TemperatureUnit.KELVIN, true)),
              MekanismLang.FLUID_PRODUCTION.translate(0.0))
        ).padding(3).clearSpacing());
        addElement(GuiTexturedElement.downArrow(this, 32, 39));
        addElement(GuiTexturedElement.downArrow(this, 142, 39));
        addElement(new GuiHorizontalRateBar(this, RecipeViewerUtils.FULL_BAR, 51, 63));
        addSlot(SlotType.INPUT, 28, 20);
        addSlot(SlotType.OUTPUT, 28, 51);
        addSlot(SlotType.INPUT, 138, 20);
        addSlot(SlotType.OUTPUT, 138, 51);
        input = addElement(GuiFluidGauge.getDummy(GaugeType.STANDARD, this, 6, 13));
        output = addElement(GuiFluidGauge.getDummy(GaugeType.STANDARD, this, 158, 13));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<FluidToFluidRecipe<BOOK_CATEGORY, BOOK_INFO>> recipeHolder, IFocusGroup focusGroup) {
        FluidToFluidRecipe<BOOK_CATEGORY, BOOK_INFO> recipe = recipeHolder.value();
        initFluid(builder, RecipeIngredientRole.INPUT, input, recipe.getInput().display());
        initFluid(builder, RecipeIngredientRole.OUTPUT, output, recipe.getOutputDisplay());
    }

    @Override
    protected void addExperienceText(IRecipeExtrasBuilder builder, float experience) {
        setExperienceTextPosition(builder.addCookingExperienceText(experience, 86, 10).setTextAlignment(HorizontalAlignment.CENTER), 48, 11);
    }
}