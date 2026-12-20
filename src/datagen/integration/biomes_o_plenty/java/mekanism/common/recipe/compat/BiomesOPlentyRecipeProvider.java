package mekanism.common.recipe.compat;

import biomesoplenty.api.item.BOPItems;
import biomesoplenty.neoforge.datagen.BOPBlockFamilies;
import java.util.Arrays;
import mekanism.api.chemical.ChemicalIds;
import mekanism.api.datagen.recipe.builder.ItemStackChemicalToItemStackRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackToChemicalRecipeBuilder;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.book.CrushingBookCategory;
import mekanism.api.recipes.book.EnrichingBookCategory;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.api.text.EnumColor;
import mekanism.common.Mekanism;
import mekanism.common.recipe.RecipeProviderUtil;
import mekanism.common.recipe.impl.CrusherRecipeProvider;
import mekanism.common.recipe.impl.EnrichingRecipeProvider;
import mekanism.common.recipe.impl.PigmentExtractingRecipeProvider;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tags.MekanismTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;

public class BiomesOPlentyRecipeProvider extends CompatRecipeProvider {

    public BiomesOPlentyRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput, String modid) {
        super(recipeOutput, advancementOutput, modid);
    }

    @Override
    protected void addRecipes() {
        String basePath = getBasePath();
        //TODO: Bio fuel recipes?
        addDyeRecipes(basePath);
        addCrushingRecipes(basePath + "crushing/");
        addEnrichingRecipes(basePath + "enriching/");
        addPrecisionSawmillRecipes(basePath + "sawing/");
        addSandRecipes(basePath + "sand/");
        //Similar to coral revival recipes allow making the salt not as dried out
        ItemStackChemicalToItemStackRecipeBuilder.injecting(
                    IngredientCreatorAccess.item().from(BOPItems.DRIED_SALT),
                    IngredientCreatorAccess.chemicalStack().from(this.chemicals, MekanismTags.Chemicals.WATER_VAPOR, 5),
                    true,
                    template(MekanismBlocks.SALT_BLOCK.getItemHolder().key())
              ).unlockedBy("in_water", insideOf(Blocks.WATER))
              .experience(0.15F)//Matches the rate vanilla has for drying sponges
              .save(output, basePath + "injecting/salt");
    }

    private void addPrecisionSawmillRecipes(String basePath) {
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.ORIGIN_OAK_PLANKS, BOPItems.ORIGIN_OAK_BOAT, BOPItems.ORIGIN_OAK_CHEST_BOAT, BOPItems.ORIGIN_OAK_SHELF, "origin_oak");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.DEAD_PLANKS, BOPItems.DEAD_BOAT, BOPItems.DEAD_CHEST_BOAT, BOPItems.DEAD_SHELF, "dead");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.EMPYREAL_PLANKS, BOPItems.EMPYREAL_BOAT, BOPItems.EMPYREAL_CHEST_BOAT, BOPItems.EMPYREAL_SHELF, "empyreal");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.FIR_PLANKS, BOPItems.FIR_BOAT, BOPItems.FIR_CHEST_BOAT, BOPItems.FIR_SHELF, "fir");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.PINE_PLANKS, BOPItems.PINE_BOAT, BOPItems.PINE_CHEST_BOAT, BOPItems.PINE_SHELF, "pine");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.MAPLE_PLANKS, BOPItems.MAPLE_BOAT, BOPItems.MAPLE_CHEST_BOAT, BOPItems.MAPLE_SHELF, "maple");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.HELLBARK_PLANKS, BOPItems.HELLBARK_BOAT, BOPItems.HELLBARK_CHEST_BOAT, BOPItems.HELLBARK_SHELF, "hellbark");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.JACARANDA_PLANKS, BOPItems.JACARANDA_BOAT, BOPItems.JACARANDA_CHEST_BOAT, BOPItems.JACARANDA_SHELF, "jacaranda");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.MAGIC_PLANKS, BOPItems.MAGIC_BOAT, BOPItems.MAGIC_CHEST_BOAT, BOPItems.MAGIC_SHELF, "magic");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.MAHOGANY_PLANKS, BOPItems.MAHOGANY_BOAT, BOPItems.MAHOGANY_CHEST_BOAT, BOPItems.MAHOGANY_SHELF, "mahogany");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.PALM_PLANKS, BOPItems.PALM_BOAT, BOPItems.PALM_CHEST_BOAT, BOPItems.PALM_SHELF, "palm");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.REDWOOD_PLANKS, BOPItems.REDWOOD_BOAT, BOPItems.REDWOOD_CHEST_BOAT, BOPItems.REDWOOD_SHELF, "redwood");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.UMBRAN_PLANKS, BOPItems.UMBRAN_BOAT, BOPItems.UMBRAN_CHEST_BOAT, BOPItems.UMBRAN_SHELF, "umbran");
        addPrecisionSawmillWoodTypeRecipes(basePath, BOPBlockFamilies.WILLOW_PLANKS, BOPItems.WILLOW_BOAT, BOPItems.WILLOW_CHEST_BOAT, BOPItems.WILLOW_SHELF, "willow");
    }

    private void addPrecisionSawmillWoodTypeRecipes(String basePath, BlockFamily family, Item boat, Item chestBoat, Item shelf, String name) {
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(this.output, this.items, basePath, family, boat, chestBoat, tag(name + "_logs"), shelf, name);
    }

    private void addSandRecipes(String basePath) {
        //Black Sandstone -> Sand
        addSandStoneToSandRecipe(basePath + "black_from_sandstone", BOPItems.BLACK_SAND, BOPItems.BLACK_SANDSTONE, BOPItems.CHISELED_BLACK_SANDSTONE,
              BOPItems.CUT_BLACK_SANDSTONE, BOPItems.SMOOTH_BLACK_SANDSTONE);
        //Orange Sandstone -> Sand
        addSandStoneToSandRecipe(basePath + "orange_from_sandstone", BOPItems.ORANGE_SAND, BOPItems.ORANGE_SANDSTONE, BOPItems.CHISELED_ORANGE_SANDSTONE,
              BOPItems.CUT_ORANGE_SANDSTONE, BOPItems.SMOOTH_ORANGE_SANDSTONE);
        //White Sandstone -> Sand
        addSandStoneToSandRecipe(basePath + "white_from_sandstone", BOPItems.WHITE_SAND, BOPItems.WHITE_SANDSTONE, BOPItems.CHISELED_WHITE_SANDSTONE,
              BOPItems.CUT_WHITE_SANDSTONE, BOPItems.SMOOTH_WHITE_SANDSTONE);
        //Mossy sand removal
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(BOPItems.MOSSY_BLACK_SAND),
                    new ItemStackTemplate(BOPItems.BLACK_SAND)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BOPItems.MOSSY_BLACK_SAND))
              .experience(EnrichingRecipeProvider.DECORATIVE_CONVERSION_EXP)
              .save(this.output, basePath + "black_mossy_removal");
        //Mossy sand creation
        infuseMoss(BOPItems.BLACK_SAND, BOPItems.MOSSY_BLACK_SAND, "mossy_black_sand_addition", basePath + "mossy/conversion_black");
    }

    private void addSandStoneToSandRecipe(String path, Item sand, Item... sandstones) {
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(sandstones),
                    new ItemStackTemplate(sand, 2)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(Arrays.stream(sandstones).map(this::hasCriterion))
              .experience(EnrichingRecipeProvider.DECORATIVE_CONVERSION_EXP)
              .save(this.output, path);
    }

    private void addDyeRecipes(String basePath) {
        //Brown
        largeDye(basePath, ItemIds.DYE.brown(), EnumColor.BROWN, BOPItems.CATTAIL);
        //Red
        dye(basePath, ItemIds.DYE.red(), EnumColor.RED, BOPItems.ORIGIN_ROSE, BOPItems.WATERLILY);
        //Green
        dye(basePath, ItemIds.DYE.green(), EnumColor.DARK_GREEN, BOPItems.TINY_CACTUS);
        //Purple
        dye(basePath, ItemIds.DYE.purple(), EnumColor.PURPLE, BOPItems.VIOLET, BOPItems.LAVENDER);
        largeDye(basePath, ItemIds.DYE.purple(), EnumColor.PURPLE, BOPItems.TALL_LAVENDER);
        //Magenta
        dye(basePath, ItemIds.DYE.magenta(), EnumColor.PINK, BOPItems.PURPLE_WILDFLOWERS);
        //Orange
        dye(basePath, ItemIds.DYE.orange(), EnumColor.ORANGE, BOPItems.ORANGE_COSMOS, BOPItems.BURNING_BLOSSOM, BOPItems.MARIGOLD);
        //Pink
        dye(basePath, ItemIds.DYE.pink(), EnumColor.BRIGHT_PINK, BOPItems.PINK_DAFFODIL, BOPItems.PINK_HIBISCUS);
        //Cyan
        dye(basePath, ItemIds.DYE.cyan(), EnumColor.DARK_AQUA, BOPItems.GLOWFLOWER);
        //Gray
        dye(basePath, ItemIds.DYE.gray(), EnumColor.DARK_GRAY, BOPItems.WILTED_LILY);
        //Light Blue
        largeDye(basePath, ItemIds.DYE.lightBlue(), EnumColor.INDIGO, BOPItems.BLUE_HYDRANGEA, BOPItems.ICY_IRIS);
        //Light Gray
        dye(basePath, ItemIds.DYE.lightGray(), EnumColor.GRAY, BOPItems.ENDBLOOM);
        //White
        dye(basePath, ItemIds.DYE.white(), EnumColor.WHITE, BOPItems.WHITE_LAVENDER, BOPItems.WHITE_PETALS);
        largeDye(basePath, ItemIds.DYE.white(), EnumColor.WHITE, BOPItems.TALL_WHITE_LAVENDER);
        //Yellow
        dye(basePath, ItemIds.DYE.yellow(), EnumColor.YELLOW, BOPItems.ORIGIN_DANDELION);
        largeDye(basePath, ItemIds.DYE.yellow(), EnumColor.YELLOW, BOPItems.GOLDENROD);
    }

    private void dye(String basePath, ResourceKey<Item> output, EnumColor color, Item... inputs) {
        ItemStackIngredient inputIngredient = IngredientCreatorAccess.item().from(inputs);
        ItemStackToItemStackRecipeBuilder.enriching(
                    inputIngredient,
                    new ItemStackTemplate(this.items.getOrThrow(output), 2)
              ).category(EnrichingBookCategory.DECORATIVE)
              .group(output)
              .unlockedBy(Arrays.stream(inputs).map(this::hasCriterion))
              .experience(EnrichingRecipeProvider.DYE_EXP)
              .save(this.output, basePath + "dye/" + color.getRegistryPrefix());
        //Flowers -> 4x dye output (See PigmentExtractingRecipeProvider#addFlowerExtractionRecipes for note)
        int flowerRate = 3 * PigmentExtractingRecipeProvider.DYE_RATE;
        ItemStackToChemicalRecipeBuilder.pigmentExtracting(
                    inputIngredient,
                    chemicalTemplate(ChemicalIds.SIMPLE_PIGMENTS.pick(color), flowerRate)
              ).group(output)
              .unlockedBy(Arrays.stream(inputs).map(this::hasCriterion))
              .experience(PigmentExtractingRecipeProvider.DYE_EXP)
              .save(this.output, basePath + "pigment_extracting/" + color.getRegistryPrefix());
    }

    private void largeDye(String basePath, ResourceKey<Item> output, EnumColor color, Item... inputs) {
        ItemStackIngredient inputIngredient = IngredientCreatorAccess.item().from(inputs);
        ItemStackToItemStackRecipeBuilder.enriching(
                    inputIngredient,
                    new ItemStackTemplate(this.items.getOrThrow(output), 4)
              ).category(EnrichingBookCategory.DECORATIVE)
              .group(output)
              .unlockedBy(Arrays.stream(inputs).map(this::hasCriterion))
              .experience(EnrichingRecipeProvider.LARGE_DYE_EXP)
              .save(this.output, basePath + "dye/large_" + color.getRegistryPrefix());
        //Flowers -> 4x dye output (See PigmentExtractingRecipeProvider#addFlowerExtractionRecipes for note)
        int largeFlowerRate = 6 * PigmentExtractingRecipeProvider.DYE_RATE;
        ItemStackToChemicalRecipeBuilder.pigmentExtracting(
                    inputIngredient,
                    chemicalTemplate(ChemicalIds.SIMPLE_PIGMENTS.pick(color), largeFlowerRate)
              ).group(output)
              .unlockedBy(Arrays.stream(inputs).map(this::hasCriterion))
              .experience(PigmentExtractingRecipeProvider.LARGE_DYE_EXP)
              .save(this.output, basePath + "pigment_extracting/large_" + color.getRegistryPrefix());
    }

    private void addCrushingRecipes(String basePath) {
        addCrusherSphaleriteRecipes(basePath + "sphalerite/");
        addCrusherOrpimentRecipes(basePath + "orpiment/");
    }

    private void addEnrichingRecipes(String basePath) {
        addEnricherSphaleriteRecipes(basePath + "sphalerite/");
        addEnricherOrpimentRecipes(basePath + "orpiment/");
    }

    private void addCrusherSphaleriteRecipes(String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BOPBlockFamilies.POLISHED_SPHALERITE, BOPBlockFamilies.SPHALERITE, "sphalerite_conversion", "from_polished");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BOPBlockFamilies.SPHALERITE_BRICK, BOPBlockFamilies.POLISHED_SPHALERITE, "polished_sphalerite_conversion", "bricks_to_polished");
        //Chiseled Sphalerite -> Sphalerite Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(BOPItems.CHISELED_SPHALERITE),
                    new ItemStackTemplate(BOPItems.SPHALERITE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("sphalerite_brick_conversion"))
              .unlockedBy(hasCriterion(BOPItems.CHISELED_SPHALERITE))
              .experience(CrusherRecipeProvider.DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_brick");

    }

    private void addEnricherSphaleriteRecipes(String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BOPBlockFamilies.SPHALERITE, BOPBlockFamilies.POLISHED_SPHALERITE, "polished_sphalerite_conversion", "to_polished");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BOPBlockFamilies.POLISHED_SPHALERITE, BOPBlockFamilies.SPHALERITE_BRICK, "sphalerite_brick_conversion", "polished_to_brick");
        //Sphalerite Bricks -> Chiseled Sphalerite
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(BOPItems.SPHALERITE_BRICKS),
                    new ItemStackTemplate(BOPItems.CHISELED_SPHALERITE)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_sphalerite_conversion"))
              .unlockedBy(hasCriterion(BOPItems.SPHALERITE_BRICKS))
              .experience(EnrichingRecipeProvider.DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "brick_to_chiseled");
    }

    private void addCrusherOrpimentRecipes(String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BOPBlockFamilies.POLISHED_ORPIMENT, BOPBlockFamilies.ORPIMENT, "orpiment_conversion", "from_polished");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BOPBlockFamilies.ORPIMENT_BRICK, BOPBlockFamilies.POLISHED_ORPIMENT, "polished_orpiment_conversion", "bricks_to_polished");
        //Chiseled Orpiment -> Orpiment Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(BOPItems.CHISELED_ORPIMENT),
                    new ItemStackTemplate(BOPItems.ORPIMENT_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("orpiment_brick_conversion"))
              .unlockedBy(hasCriterion(BOPItems.CHISELED_ORPIMENT))
              .experience(CrusherRecipeProvider.DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_brick");
    }

    private void addEnricherOrpimentRecipes(String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BOPBlockFamilies.ORPIMENT, BOPBlockFamilies.POLISHED_ORPIMENT, "polished_orpiment_conversion", "to_polished");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BOPBlockFamilies.POLISHED_ORPIMENT, BOPBlockFamilies.ORPIMENT_BRICK, "orpiment_brick_conversion", "polished_to_brick");
        //Orpiment Bricks -> Chiseled Orpiment
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(BOPItems.ORPIMENT_BRICKS),
                    new ItemStackTemplate(BOPItems.CHISELED_ORPIMENT)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_orpiment_conversion"))
              .unlockedBy(hasCriterion(BOPItems.ORPIMENT_BRICKS))
              .experience(EnrichingRecipeProvider.DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "brick_to_chiseled");
    }
}