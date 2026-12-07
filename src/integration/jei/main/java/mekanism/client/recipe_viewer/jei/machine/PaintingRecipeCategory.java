package mekanism.client.recipe_viewer.jei.machine;

import mekanism.api.IMekanismAccess;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.api.recipes.book.PaintingBookCategory;
import mekanism.api.recipes.book.PaintingBookCategory.PaintingBookInfo;
import mekanism.api.recipes.display.slot.WithAmountSlotDisplay;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.gauge.GuiGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.recipe_viewer.RecipeViewerUtils;
import mekanism.client.recipe_viewer.color.PaintingColorDetails;
import mekanism.client.recipe_viewer.jei.HolderRecipeCategory;
import mekanism.client.recipe_viewer.type.IRecipeViewerRecipeType;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.machine.TileEntityPaintingMachine;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PaintingRecipeCategory extends HolderRecipeCategory<ItemStackChemicalToItemStackRecipe<PaintingBookCategory, PaintingBookInfo>> {

    private static final String CHEMICAL_INPUT = "chemicalInput";

    private final PaintingColorDetails colorDetails;
    private final GuiGauge<?> inputChemical;
    private final GuiSlot inputSlot;
    private final GuiSlot output;

    public PaintingRecipeCategory(IGuiHelper helper, IRecipeViewerRecipeType<ItemStackChemicalToItemStackRecipe<PaintingBookCategory, PaintingBookInfo>> recipeType) {
        super(helper, recipeType);
        inputSlot = addSlot(SlotType.INPUT, 45, 35);
        addSlot(SlotType.POWER, 144, 35).with(SlotOverlay.POWER);
        output = addSlot(SlotType.OUTPUT, 116, 35);
        addElement(new GuiVerticalPowerBar(this, RecipeViewerUtils.FULL_BAR, 164, 15));
        inputChemical = addElement(GuiChemicalGauge.getDummy(GaugeType.STANDARD.with(DataType.INPUT), this, 25, 13));
        addSimpleProgress(ProgressType.LARGE_RIGHT, 64, 39).colored(colorDetails = new PaintingColorDetails());
    }

    @Override
    public void draw(RecipeHolder<ItemStackChemicalToItemStackRecipe<PaintingBookCategory, PaintingBookInfo>> recipeHolder, IRecipeSlotsView recipeSlotsView,
          GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        //Set what the "current" recipe is for our color details, before bothering to draw the arrow
        colorDetails.setIngredient(getDisplayedStack(recipeSlotsView, CHEMICAL_INPUT, IMekanismAccess.INSTANCE.jeiHelper().getChemicalIngredientType(), ChemicalStack.EMPTY));
        super.draw(recipeHolder, recipeSlotsView, guiGraphics, mouseX, mouseY);
        colorDetails.reset();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ItemStackChemicalToItemStackRecipe<PaintingBookCategory, PaintingBookInfo>> recipeHolder, IFocusGroup focusGroup) {
        ItemStackChemicalToItemStackRecipe<PaintingBookCategory, PaintingBookInfo> recipe = recipeHolder.value();
        initItem(builder, RecipeIngredientRole.INPUT, inputSlot, recipe.getItemInput().display());
        WithAmountSlotDisplay chemicalInput = recipe.getChemicalInput().display();
        if (recipe.perTickUsage()) {
            chemicalInput = chemicalInput.scale(TileEntityPaintingMachine.BASE_TICKS_REQUIRED);
        }
        initChemical(builder, RecipeIngredientRole.INPUT, inputChemical, chemicalInput)
              .setSlotName(CHEMICAL_INPUT);
        initItem(builder, RecipeIngredientRole.OUTPUT, output, recipe.getOutputDisplay());
    }

    @Override
    protected void addExperienceText(IRecipeExtrasBuilder builder, float experience) {
        setExperienceTextPosition(builder.addCookingExperienceText(experience, ProgressType.LARGE_RIGHT.getWidth(), 10).setTextAlignment(HorizontalAlignment.CENTER), 64, 29);
    }
}