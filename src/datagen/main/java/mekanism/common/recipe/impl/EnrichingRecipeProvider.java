package mekanism.common.recipe.impl;

import java.util.Arrays;
import java.util.Map;
import mekanism.api.chemical.Chemical;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.book.CrushingBookCategory;
import mekanism.api.recipes.book.EnrichingBookCategory;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;
import mekanism.common.recipe.RecipeProviderUtil;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import mekanism.common.tags.MekanismTags;
import mekanism.common.util.RegistryUtils;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;

public class EnrichingRecipeProvider extends BaseSubRecipeProvider {

    /// Mirror the amount vanilla considers small for basic things like smelting sand to glass or stone to smooth stone
    public static final float DECORATIVE_CONVERSION_EXP = 0.1F;
    /// Mirror the amount vanilla considers small for simple common dye ingredients like sea pickles
    public static final float DYE_EXP = 0.1F;
    public static final float LARGE_DYE_EXP = DYE_EXP * 2;
    private static final float UNPACKING_EXP = 0.1F;

    EnrichingRecipeProvider(HolderGetter<Item> items, HolderGetter<Fluid> fluids, HolderGetter<Chemical> chemicals) {
        super(items, fluids, chemicals);
    }

    @Override
    public void addRecipes(RecipeOutput output) {
        String basePath = "enriching/";
        addEnrichingConversionRecipes(output, basePath + "conversion/");
        addEnrichingDeoxidizingRecipes(output, basePath + "deoxidizing/");
        addEnrichingDyeRecipes(output, basePath + "dye/");
        addEnrichingEnrichedRecipes(output, basePath + "enriched/");
        //Charcoal
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, MekanismTags.Items.DUSTS_CHARCOAL),
                    template(ItemIds.CHARCOAL)
              ).unlockedBy("has_charcoal_dust", has(MekanismTags.Items.DUSTS_CHARCOAL))
              .experience(0.1F / 2)
              .save(output, basePath + "charcoal");
        //Charcoal dust
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, MekanismTags.Items.DUSTS_WOOD, 8),
                    MekanismItems.CHARCOAL_DUST.asTemplate()
              ).unlockedBy("has_sawdust", has(MekanismTags.Items.DUSTS_WOOD))
              .experience(0.025F)
              .save(output, basePath + "charcoal_dust");
        //Clay ball
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CLAY),
                    template(ItemIds.CLAY_BALL, 4)
              ).unlockedBy(hasCriterion(BlockItemIds.CLAY))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "clay_ball");
        //Glowstone dust
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.GLOWSTONE),
                    template(ItemIds.GLOWSTONE_DUST, 4)
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy(hasCriterion(BlockItemIds.GLOWSTONE))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "glowstone_dust");
        //HDPE Sheet
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().fromHolder(MekanismItems.HDPE_PELLET, 3),
                    MekanismItems.HDPE_SHEET.asTemplate()
              ).unlockedBy(hasCriterion(MekanismItems.HDPE_PELLET))
              .experience(0.35F)
              .save(output, basePath + "hdpe_sheet");
        //Salt
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().fromHolder(MekanismBlocks.SALT_BLOCK.getItemHolder()),
                    MekanismItems.SALT.asTemplate(4)
              ).unlockedBy("has_salt", has(MekanismBlocks.SALT_BLOCK))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "salt");
        //String
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.COBWEB),
                    template(BlockItemIds.TRIPWIRE, 9)//Value based on bedrock crafting recipe
              ).unlockedBy(hasCriterion(BlockItemIds.COBWEB))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "string");
    }

    private void addEnrichingConversionRecipes(RecipeOutput output, String basePath) {
        addEnrichingMudConversionRecipes(output, basePath + "mud/");
        addEnrichingStoneConversionRecipes(output, basePath + "stone/");
        addEnrichingCinnabarConversionRecipes(output, basePath + "cinnabar/");
        addEnrichingPackedIceConversionRecipes(output, basePath + "packed_ice/");
        addEnrichingSulfurConversionRecipes(output, basePath + "sulfur/");
        addEnrichingTuffConversionRecipes(output, basePath + "tuff/");
        addEnrichingBlackstoneConversionRecipes(output, basePath + "blackstone/");
        addEnrichingDeepslateConversionRecipes(output, basePath + "deepslate/");
        addEnrichingQuartzRecipes(output, basePath + "quartz/");
        addEnrichingCalciteRecipes(output, basePath + "calcite/");
        addEnrichingGraniteRecipes(output, basePath + "granite/");
        addEnrichingDioriteRecipes(output, basePath + "diorite/");
        addEnrichingAndesiteRecipes(output, basePath + "andesite/");
        addEnrichingResinRecipes(output, basePath + "resin/");
        addEnrichingMossyConversionRecipes(output, basePath + "mossy/");
        //Purpur Pillar -> Purpur Block
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PURPUR_BLOCK),
                    template(BlockItemIds.PURPUR_PILLAR)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.PURPUR_BLOCK))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "purpur_pillar_from_block");
        //Snow Blocks -> Snow Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SNOW_BLOCK),
                    template(BlockItemIds.SNOW_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("snow_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.SNOW_BLOCK))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "snow_block_to_bricks");
        //Gravel -> flint
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.GRAVELS),
                    template(ItemIds.FLINT)
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_gravel", has(Tags.BlockItems.GRAVELS))
              .experience(0.3F)
              .save(output, basePath + "gravel_to_flint");
        //Gunpowder -> flint
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, Tags.Items.GUNPOWDERS),
                    template(ItemIds.FLINT)
              ).unlockedBy("has_gunpowder", has(Tags.Items.GUNPOWDERS))
              .experience(0.45F)
              .save(output, basePath + "gunpowder_to_flint");
        //Sand -> gravel
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.SANDS),
                    template(BlockItemIds.GRAVEL)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy("has_sand", has(Tags.BlockItems.SANDS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "sand_to_gravel");
        //Soul Sand -> soul soil
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SOUL_SAND),
                    template(BlockItemIds.SOUL_SOIL)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.SOUL_SAND))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "soul_sand_to_soul_soil");
        //Basalt or Smooth -> polished basalt
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items,
                          BlockItemIds.BASALT,
                          BlockItemIds.SMOOTH_BASALT
                    ),
                    template(BlockItemIds.POLISHED_BASALT)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.BASALT))
              .unlockedBy(hasCriterion(BlockItemIds.SMOOTH_BASALT))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "basalt_or_smooth_to_polished_basalt");
        //Cracked nether bricks -> nether bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_NETHER_BRICKS),
                    template(BlockItemIds.NETHER_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_NETHER_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_nether_bricks_to_nether_bricks");
        //Nether bricks -> chiseled nether bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.NETHER_BRICKS),
                    template(BlockItemIds.CHISELED_NETHER_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.NETHER_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "nether_bricks_to_chiseled_nether_bricks");
    }

    private void addEnrichingMudConversionRecipes(RecipeOutput output, String basePath) {
        //Mud -> clay
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.MUD),
                    template(BlockItemIds.CLAY)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.MUD))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "to_clay");
        //Packed mud -> mud bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PACKED_MUD),
                    template(BlockItemIds.MUD_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.PACKED_MUD))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "packed_to_bricks");
    }

    private void addEnrichingStoneConversionRecipes(RecipeOutput output, String basePath) {
        //Stone -> cracked stone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.STONE),
                    template(BlockItemIds.CRACKED_STONE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.STONE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "to_cracked_bricks");
        //Cracked stone bricks -> stone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_STONE_BRICKS),
                    template(BlockItemIds.STONE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_STONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_bricks_to_bricks");
        //Stone bricks -> chiseled stone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.STONE_BRICKS),
                    template(BlockItemIds.CHISELED_STONE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.STONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_chiseled_bricks");
    }

    private void addEnrichingCinnabarConversionRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.CINNABAR, BlockFamilies.POLISHED_CINNABAR, "polished_cinnabar_conversion", "to_polished");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.POLISHED_CINNABAR, BlockFamilies.CINNABAR_BRICKS, "cinnabar_brick_conversion", "polished_to_brick");
        //Cinnabar Bricks -> Chiseled Cinnabar
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CINNABAR_BRICKS),
                    template(BlockItemIds.CHISELED_CINNABAR)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_cinnabar_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CINNABAR_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "brick_to_chiseled");
    }

    private void addEnrichingPackedIceConversionRecipes(RecipeOutput output, String basePath) {
        //Packed Ice -> Packed Ice Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PACKED_ICE),
                    template(BlockItemIds.PACKED_ICE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("packed_ice_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.PACKED_ICE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "to_bricks");
        //Packed Ice Bricks -> Chiseled Packed Ice
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PACKED_ICE_BRICKS),
                    template(BlockItemIds.CHISELED_PACKED_ICE)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_packed_ice_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.PACKED_ICE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_chiseled");
    }

    private void addEnrichingSulfurConversionRecipes(RecipeOutput output, String basePath) {
        //Sulfur Dust -> Sulfur Spike
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, MekanismTags.Items.DUSTS_SULFUR),
                    template(BlockItemIds.SULFUR_SPIKE)
              ).unlockedBy("has_sulfur_dust", has(MekanismTags.Items.DUSTS_SULFUR))
              .experience(0.45F)
              .save(output, basePath + "dust_to_spike");
        //Sulfur Spike -> gunpowder
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SULFUR_SPIKE),
                    template(ItemIds.GUNPOWDER)
              ).unlockedBy(hasCriterion(BlockItemIds.SULFUR_SPIKE))
              .experience(0.45F)
              .save(output, basePath + "spike_to_gunpowder");

        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.SULFUR, BlockFamilies.POLISHED_SULFUR, "polished_sulfur_conversion", "to_polished");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.POLISHED_SULFUR, BlockFamilies.SULFUR_BRICKS, "sulfur_brick_conversion", "polished_to_brick");
        //Sulfur Bricks -> Chiseled Sulfur
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SULFUR_BRICKS),
                    template(BlockItemIds.CHISELED_SULFUR)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_sulfur_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.SULFUR_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "brick_to_chiseled");
    }

    private void addEnrichingTuffConversionRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.TUFF, BlockFamilies.POLISHED_TUFF, "polished_tuff_conversion", "to_polished");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.POLISHED_TUFF, BlockFamilies.TUFF_BRICKS, "tuff_brick_conversion", "polished_to_brick");
        //Tuff Bricks -> Chiseled Tuff
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.TUFF_BRICKS),
                    template(BlockItemIds.CHISELED_TUFF)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_tuff_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.TUFF_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "brick_to_chiseled");
    }

    private void addEnrichingDeepslateConversionRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.COBBLED_DEEPSLATE, BlockFamilies.DEEPSLATE, "deepslate_conversion", "from_cobbled");
        RecipeProviderUtil.addEnrichingRecipeNoBase(output, basePath, items, BlockFamilies.COBBLED_DEEPSLATE, BlockFamilies.POLISHED_DEEPSLATE, "polished_deepslate_conversion", "cobbled_to_polished");
        //Deepslate -> Polished Deepslate
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DEEPSLATE),
                    template(BlockItemIds.POLISHED_DEEPSLATE)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("polished_deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.DEEPSLATE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "to_polished");

        //Chiseled Deepslate -> Cracked Deepslate Tiles
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_DEEPSLATE),
                    template(BlockItemIds.CRACKED_DEEPSLATE_TILES)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("deepslate_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_DEEPSLATE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_cracked_tile");

        //Cracked Deepslate Tiles -> Deepslate Tiles
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_DEEPSLATE_TILES),
                    template(BlockItemIds.DEEPSLATE_TILES)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("deepslate_tile_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_DEEPSLATE_TILES))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_tile_to_tile");
        //Cracked Deepslate Bricks -> Deepslate Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_DEEPSLATE_BRICKS),
                    template(BlockItemIds.DEEPSLATE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("deepslate_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_DEEPSLATE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_bricks_to_bricks");

        //Deepslate Tiles -> Cracked Deepslate Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DEEPSLATE_TILES),
                    template(BlockItemIds.CRACKED_DEEPSLATE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("cracked_deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.DEEPSLATE_TILES))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "tiles_to_cracked_bricks");
        RecipeProviderUtil.addEnrichingRecipeNoBase(output, basePath, items, BlockFamilies.DEEPSLATE_TILES, BlockFamilies.DEEPSLATE_BRICKS, "deepslate_brick_conversion", "tile_to_brick");

        //Polished Deepslate -> Chiseled Deepslate
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.POLISHED_DEEPSLATE),
                    template(BlockItemIds.CHISELED_DEEPSLATE)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.POLISHED_DEEPSLATE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "polished_chiseled");
        RecipeProviderUtil.addEnrichingRecipeNoBase(output, basePath, items, BlockFamilies.POLISHED_DEEPSLATE, BlockFamilies.DEEPSLATE_TILES, "deepslate_tile_conversion", "polished_to_tile");
    }

    private void addEnrichingBlackstoneConversionRecipes(RecipeOutput output, String basePath) {
        //Polished blackstone -> cracked polished blackstone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.POLISHED_BLACKSTONE),
                    template(BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("cracked_blackstone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.POLISHED_BLACKSTONE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "to_cracked_bricks");
        //Polished blackstone bricks -> chiseled polished blackstone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.POLISHED_BLACKSTONE_BRICKS),
                    template(BlockItemIds.CHISELED_POLISHED_BLACKSTONE)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_blackstone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.POLISHED_BLACKSTONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_chiseled_bricks");

        //Cracked polished blackstone bricks -> polished blackstone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS),
                    template(BlockItemIds.POLISHED_BLACKSTONE_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .group(Mekanism.rl("polished_blackstone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_bricks_to_bricks");
    }

    private void addEnrichingCalciteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.CALCITE, BlockFamilies.POLISHED_CALCITE, "polished_calcite_conversion", "to_polished");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.POLISHED_CALCITE, BlockFamilies.POLISHED_CALCITE_BRICKS, "brick_calcite_conversion", "polished_to_bricks");
    }

    private void addEnrichingGraniteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.GRANITE, BlockFamilies.POLISHED_GRANITE, "polished_granite_conversion", "to_polished");
    }

    private void addEnrichingDioriteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.DIORITE, BlockFamilies.POLISHED_DIORITE, "polished_diorite_conversion", "to_polished");
    }

    private void addEnrichingAndesiteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.ANDESITE, BlockFamilies.POLISHED_ANDESITE, "polished_andesite_conversion", "to_polished");
    }

    private void addEnrichingQuartzRecipes(RecipeOutput output, String basePath) {
        //Quartz Block -> Quartz Item
        BlockItemId[] quartzBlocks = {
              BlockItemIds.QUARTZ_BLOCK,
              BlockItemIds.QUARTZ_BRICKS,
              BlockItemIds.CHISELED_QUARTZ_BLOCK,
              BlockItemIds.QUARTZ_PILLAR
        };
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, quartzBlocks),
                    template(ItemIds.QUARTZ, 4)
              ).unlockedBy(Arrays.stream(quartzBlocks).map(this::hasCriterion))
              .experience(UNPACKING_EXP * 2)
              .save(output, basePath + "to_item");

        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.SMOOTH_QUARTZ, BlockFamilies.QUARTZ, "quartz_conversion", "from_smooth_quartz");
    }

    private void addEnrichingResinRecipes(RecipeOutput output, String basePath) {
        //Resin Bricks -> Resin Blocks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.STORAGE_BLOCKS_RESIN),
                    template(BlockItemIds.RESIN_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy("has_resin_block", has(Tags.BlockItems.STORAGE_BLOCKS_RESIN))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "block_to_bricks");
        //Chiseled Resin Bricks -> Resin Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.RESIN_BRICKS),
                    template(BlockItemIds.CHISELED_RESIN_BRICKS)
              ).category(EnrichingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.RESIN_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_chiseled");
    }

    private void addEnrichingMossyConversionRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.MOSSY_STONE_BRICKS, BlockFamilies.STONE_BRICK, "mossy_stone_brick_removal", "stone_bricks");
        RecipeProviderUtil.addEnrichingRecipe(output, basePath, items, BlockFamilies.MOSSY_COBBLESTONE, BlockFamilies.COBBLESTONE, "mossy_cobble_removal", "cobblestone");
    }

    private void addEnrichingDeoxidizingRecipes(RecipeOutput output, String basePath) {
        //Generate baseline recipes from weathering recipe set
        for (Map.Entry<Block, Block> entry : WeatheringCopper.PREVIOUS_BY_BLOCK.get().entrySet()) {
            Block input = entry.getKey();
            Block result = entry.getValue();
            String path = RegistryUtils.getPath(result);
            String group = null;
            //Note: This doesn't need to worry about waxed
            if (path.startsWith("oxidized_")) {
                Mekanism.logger.warn("Found oxidized output for deoxidizing? This doesn't make sense. From: {} to {}", BuiltInRegistries.BLOCK.getKey(input),
                      BuiltInRegistries.BLOCK.getKey(result));
            } else if (path.startsWith("weathered_")) {
                group = "oxidized_to_weathered";
            } else if (path.startsWith("exposed_")) {
                group = "weathered_to_exposed";
            } else {
                group = "exposed_to_unaffected";
            }
            ItemStackToItemStackRecipeBuilder.enriching(
                        IngredientCreatorAccess.item().from(input),
                        new ItemStackTemplate(result.asItem())
                  ).category(EnrichingBookCategory.BUILDING)
                  .group(group)
                  .unlockedBy("has_oxidized", has(input.asItem()))
                  .experience(DECORATIVE_CONVERSION_EXP)
                  .save(output, basePath + path);
        }
    }

    private void addEnrichingDyeRecipes(RecipeOutput output, String basePath) {
        int largeAmount = 4;
        int smallAmount = 2;
        //Red
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.red(), largeAmount, LARGE_DYE_EXP, "large_red", BlockItemIds.ROSE_BUSH);
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.red(), smallAmount, DYE_EXP, "small_red",
              ItemIds.BEETROOT,
              BlockItemIds.POPPY.item(),
              BlockItemIds.RED_TULIP.item()
        );
        //Cyan
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.cyan(), largeAmount, LARGE_DYE_EXP, "large_cyan", BlockItemIds.PITCHER_PLANT);
        //Green
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.green(), smallAmount, DYE_EXP, "green", Tags.Items.CROPS_CACTUS);
        //Light gray
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.lightGray(), smallAmount, DYE_EXP, "light_gray",
              BlockItemIds.AZURE_BLUET,
              BlockItemIds.OXEYE_DAISY,
              BlockItemIds.WHITE_TULIP
        );
        //Gray
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.gray(), smallAmount, DYE_EXP, "gray", BlockItemIds.CLOSED_EYEBLOSSOM);
        //Pink
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.pink(), largeAmount, LARGE_DYE_EXP, "large_pink", BlockItemIds.PEONY);
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.pink(), smallAmount, DYE_EXP, "small_pink",
              BlockItemIds.CACTUS_FLOWER,
              BlockItemIds.PINK_TULIP,
              BlockItemIds.PINK_PETALS
        );
        //Lime
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.lime(), smallAmount, DYE_EXP, "lime", BlockItemIds.SEA_PICKLE);
        //Yellow
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.yellow(), largeAmount, LARGE_DYE_EXP, "large_yellow", BlockItemIds.SUNFLOWER);
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.yellow(), smallAmount, DYE_EXP, "small_yellow",
              BlockItemIds.DANDELION,
              BlockItemIds.GOLDEN_DANDELION,
              BlockItemIds.WILDFLOWERS
        );
        //Light blue
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.lightBlue(), smallAmount, DYE_EXP, "light_blue", BlockItemIds.BLUE_ORCHID);
        //Magenta
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.magenta(), largeAmount, LARGE_DYE_EXP, "large_magenta", BlockItemIds.LILAC);
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.magenta(), smallAmount, DYE_EXP, "small_magenta", BlockItemIds.ALLIUM);
        //Orange
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.orange(), smallAmount, DYE_EXP, "orange",
              BlockItemIds.OPEN_EYEBLOSSOM,
              BlockItemIds.ORANGE_TULIP,
              BlockItemIds.TORCHFLOWER
        );
        //Blue
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.blue(), smallAmount, DYE_EXP, "blue",
              BlockItemIds.CORNFLOWER.item(),
              ItemIds.LAPIS_LAZULI
        );
        //Brown
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.brown(), smallAmount, DYE_EXP, "brown", Tags.Items.CROPS_COCOA_BEAN);
        //Black
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.black(), smallAmount, DYE_EXP, "black",
              ItemIds.INK_SAC,
              BlockItemIds.WITHER_ROSE.item()
        );
        //White
        RecipeProviderUtil.addEnrichingDyeRecipe(output, items, basePath, ItemIds.DYE.white(), smallAmount, DYE_EXP, "white",
              ItemIds.BONE_MEAL,
              BlockItemIds.LILY_OF_THE_VALLEY.item()
        );
    }

    private void addEnrichingEnrichedRecipes(RecipeOutput output, String basePath) {
        //Carbon
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.COALS),
                    MekanismItems.ENRICHED_CARBON.asTemplate()
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_coal", has(ItemTags.COALS))
              .experience(0.5F)
              .save(output, basePath + "carbon");
        //Diamond
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, Tags.Items.GEMS_DIAMOND),
                    MekanismItems.ENRICHED_DIAMOND.asTemplate()
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND))
              .experience(1)
              .save(output, basePath + "diamond");
        //Redstone
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, Tags.Items.DUSTS_REDSTONE),
                    MekanismItems.ENRICHED_REDSTONE.asTemplate()
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE))
              .experience(0.5F)
              .save(output, basePath + "redstone");
        //Refined Obsidian
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, MekanismTags.Items.DUSTS_REFINED_OBSIDIAN),
                    MekanismItems.ENRICHED_OBSIDIAN.asTemplate()
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_refined_obsidian_dust", has(MekanismTags.Items.DUSTS_REFINED_OBSIDIAN))
              .experience(1.5F)
              .save(output, basePath + "refined_obsidian");
        //Gold
        TagKey<Item> goldDust = MekanismTags.Items.getProcessedResource(ResourceType.DUST, PrimaryResource.GOLD);
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, goldDust),
                    MekanismItems.ENRICHED_GOLD.asTemplate()
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_gold_dust", has(goldDust))
              .experience(0.5F)
              .save(output, basePath + "gold");
        //Tin
        TagKey<Item> tinDust = MekanismTags.Items.getProcessedResource(ResourceType.DUST, PrimaryResource.TIN);
        ItemStackToItemStackRecipeBuilder.enriching(
                    IngredientCreatorAccess.item().from(this.items, tinDust),
                    MekanismItems.ENRICHED_TIN.asTemplate()
              ).category(EnrichingBookCategory.EFFICIENCY)
              .unlockedBy("has_tin_dust", has(tinDust))
              .experience(0.5F)
              .save(output, basePath + "tin");
    }
}