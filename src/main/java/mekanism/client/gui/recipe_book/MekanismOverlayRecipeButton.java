package mekanism.client.gui.recipe_book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.fluid.IFluidTank;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.recipes.display.recipe.MekanismRecipeDisplay;
import mekanism.api.recipes.ingredients.chemical.display.ChemicalStackContentsFactory;
import mekanism.api.resource.IResourceContainer;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.GuiUtils.TilingDirection;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.FluidTextureType;
import mekanism.common.MekanismLang;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.OverlayRecipeButton;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonColors;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.display.FluidStackContentsFactory;

//TODO - 26.4: Make this extend OverlayRecipeButton directly
public class MekanismOverlayRecipeButton {

    private static final WidgetSprites ONE_INPUT = OverlayRecipeComponent.FURNACE_SPRITES;
    private static final WidgetSprites TWO_INPUT;
    private static final WidgetSprites THREE_INPUT;
    private static final WidgetSprites FALLBACK_INPUT = OverlayRecipeComponent.CRAFTING_SPRITES;

    static {
        //TODO - 26.3: Replace these with dedicated custom sprites
        TWO_INPUT = FALLBACK_INPUT;
        THREE_INPUT = FALLBACK_INPUT;
    }

    //Don't bother joining as they are still separate to make it easier in 26.4 to make this a proper subclass instead
    @SuppressWarnings("JoinDeclarationAndAssignmentJava")
    public static OverlayRecipeButton construct(OverlayRecipeComponent parent, int x, int y, RecipeDisplayId id, RecipeDisplay recipe, ContextMap context, boolean isCraftable,
          SlotSelectTime slotSelectTime, Supplier<Font> fontSupplier, List<? extends IResourceContainer<?>> inputs) {
        List<OverlayRecipeComponent.Pos> slots = new ArrayList<>();
        List<ChemicalPos> chemicalTanks = new ArrayList<>();
        List<FluidPos> fluidTanks = new ArrayList<>();
        List<SlotDisplay> ingredients;
        Object result;
        if (recipe instanceof FurnaceRecipeDisplay furnaceRecipe) {
            ingredients = List.of(furnaceRecipe.ingredient());
            result = furnaceRecipe.result().resolveForFirstStack(context);
        } else if (recipe instanceof MekanismRecipeDisplay mekanismRecipe) {
            ingredients = mekanismRecipe.ingredients();
            SlotDisplay resultDisplay = mekanismRecipe.result();
            Optional<?> optionalResult = resultDisplay.resolve(context, SlotDisplay.ItemStackContentsFactory.INSTANCE).findFirst();
            if (optionalResult.isEmpty()) {
                optionalResult = resultDisplay.resolve(context, FluidStackContentsFactory.INSTANCE).findFirst();
                if (optionalResult.isEmpty()) {
                    optionalResult = resultDisplay.resolve(context, ChemicalStackContentsFactory.INSTANCE).findFirst();
                }
            }
            result = optionalResult.<Object>map(Function.identity()).orElse(ItemStack.EMPTY);
        } else {
            ingredients = Collections.emptyList();
            result = ItemStack.EMPTY;
        }
        int inputCount = inputs.size();
        if (ingredients.size() == inputCount) {
            for (int i = 0; i < inputCount; i++) {
                SlotDisplay ingredient = ingredients.get(i);
                int xPos;
                int yPos = 1;
                switch (inputCount) {
                    case 1 -> xPos = 1;
                    case 2 -> xPos = i == 0 ? 0 : 2;
                    case 3 -> {
                        xPos = i;
                        yPos = i == 1 ? 0 : 2;
                    }
                    default -> {
                        xPos = i % 3;
                        yPos = i / 3;
                    }
                }
                switch (inputs.get(i)) {
                    case IInventorySlot _ -> {
                        List<ItemStack> items = ingredient.resolveForStacks(context);
                        if (!items.isEmpty()) {
                            slots.add(OverlayRecipeComponent.createGridPos(xPos, yPos, items));
                        }
                    }
                    case IFluidTank _ -> {
                        List<FluidStack> fluids = ingredient.resolve(context, FluidStackContentsFactory.INSTANCE).toList();
                        if (!fluids.isEmpty()) {
                            fluidTanks.add(createFluidGridPos(xPos, yPos, fluids));
                        }
                    }
                    case IChemicalTank _ -> {
                        List<ChemicalStack> chemicals = ingredient.resolve(context, ChemicalStackContentsFactory.INSTANCE).toList();
                        if (!chemicals.isEmpty()) {
                            chemicalTanks.add(createChemicalGridPos(xPos, yPos, chemicals));
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        //TODO: These three should be proper fields as well (which is why they aren't joined with their assignment)
        final List<OverlayRecipeComponent.Pos> items;
        final List<ChemicalPos> chemicals;
        final List<FluidPos> fluids;
        final WidgetSprites sprites;
        sprites = switch (inputCount) {
            case 1 -> ONE_INPUT;
            case 2 -> TWO_INPUT;
            case 3 -> THREE_INPUT;
            default -> FALLBACK_INPUT;
        };
        items = List.copyOf(slots);
        chemicals = List.copyOf(chemicalTanks);
        fluids = List.copyOf(fluidTanks);
        //Pass no items so that super doesn't try to render them, and we can instead render them with a count if necessary
        return parent.new OverlayRecipeButton(x, y, id, ItemStack.EMPTY, isCraftable, sprites, Collections.emptyList(), slotSelectTime) {
            @Override
            protected void extractContents(GuiGraphicsExtractor graphics) {
                super.extractContents(graphics);
                float gridPosX = getX() + 2;
                float gridPosY = getY() + 2;
                Font font = fontSupplier.get();
                //Render here instead of in super so that we can support rendering stack size
                for (OverlayRecipeComponent.Pos pos : items) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(gridPosX + pos.x(), gridPosY + pos.y());
                    graphics.pose().scale(OverlayRecipeComponent.ITEM_RENDER_SCALE, OverlayRecipeComponent.ITEM_RENDER_SCALE);
                    graphics.pose().translate(-8.0F, -8.0F);
                    ItemStack stack = pos.selectIngredient(slotSelectTime.currentIndex());
                    graphics.item(stack, 0, 0);
                    graphics.itemCount(font, stack, 0, 0, null);
                    graphics.pose().popMatrix();
                }
                for (FluidPos pos : fluids) {
                    FluidStack fluidStack = pos.selectIngredient(slotSelectTime.currentIndex());
                    extractSpriteState(graphics, font, pos.x, pos.y, gridPosX, gridPosY, MekanismRenderer.getFluidTexture(fluidStack, FluidTextureType.STILL),
                          MekanismRenderer.getColorARGB(fluidStack), fluidStack.amount());
                }
                for (ChemicalPos pos : chemicals) {
                    ChemicalStack chemicalStack = pos.selectIngredient(slotSelectTime.currentIndex());
                    extractSpriteState(graphics, font, pos.x, pos.y, gridPosX, gridPosY, MekanismRenderer.getChemicalTexture(chemicalStack), MekanismRenderer.color(chemicalStack),
                          chemicalStack.amount());
                }
            }

            private void extractSpriteState(GuiGraphicsExtractor graphics, Font font, int posX, int posY, float gridPosX, float gridPosY, TextureAtlasSprite sprite,
                  int tint, int amount) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(gridPosX + posX, gridPosY + posY);
                graphics.pose().scale(OverlayRecipeComponent.ITEM_RENDER_SCALE, OverlayRecipeComponent.ITEM_RENDER_SCALE);
                graphics.pose().translate(-8.0F, -8.0F);
                GuiUtils.drawTiledSprite(graphics, 0, 0, 16, 16, sprite, TilingDirection.UP_RIGHT, tint);
                if (amount != 1) {
                    String amountText = String.valueOf(amount);
                    graphics.text(font, amountText, 17 - font.width(amountText), 9, CommonColors.WHITE, true);
                }
                graphics.pose().popMatrix();
            }

            @Override
            protected MutableComponent createNarrationMessage() {
                return MekanismLang.NARRATE_RECIPE.translate(result);
            }
        };
    }

    protected static FluidPos createFluidGridPos(int gridXPos, int gridYPos, List<FluidStack> fluidStacks) {
        return new FluidPos(3 + gridXPos * 7, 3 + gridYPos * 7, fluidStacks);
    }

    protected static ChemicalPos createChemicalGridPos(int gridXPos, int gridYPos, List<ChemicalStack> chemicalStacks) {
        return new ChemicalPos(3 + gridXPos * 7, 3 + gridYPos * 7, chemicalStacks);
    }

    protected record FluidPos(int x, int y, List<FluidStack> fluidIngredients) {

        protected FluidPos {
            if (fluidIngredients.isEmpty()) {
                throw new IllegalArgumentException("Ingredient list must be non-empty");
            }
        }

        public FluidStack selectIngredient(int currentIndex) {
            return this.fluidIngredients.get(currentIndex % this.fluidIngredients.size());
        }
    }

    protected record ChemicalPos(int x, int y, List<ChemicalStack> chemicalIngredients) {

        protected ChemicalPos {
            if (chemicalIngredients.isEmpty()) {
                throw new IllegalArgumentException("Ingredient list must be non-empty");
            }
        }

        public ChemicalStack selectIngredient(int currentIndex) {
            return this.chemicalIngredients.get(currentIndex % this.chemicalIngredients.size());
        }
    }
}