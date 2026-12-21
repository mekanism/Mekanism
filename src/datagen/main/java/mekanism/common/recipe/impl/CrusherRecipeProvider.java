package mekanism.common.recipe.impl;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;
import mekanism.api.chemical.Chemical;
import mekanism.api.datagen.recipe.RecipeCriterion;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.book.CrushingBookCategory;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;
import mekanism.common.recipe.RecipeProviderUtil;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.util.RegistryUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;

public class CrusherRecipeProvider extends BaseSubRecipeProvider {

    /// Mirror the amount vanilla considers small for basic things like smelting sand to glass or stone to smooth stone
    public static final float DECORATIVE_CONVERSION_EXP = 0.1F;
    private static final float UNPACKING_EXP = 0.1F;

    CrusherRecipeProvider(HolderGetter<Item> items, HolderGetter<Fluid> fluids, HolderGetter<Chemical> chemicals) {
        super(items, fluids, chemicals);
    }

    @Override
    public void addRecipes(RecipeOutput output) {
        String basePath = "crushing/";
        addCrusherBioFuelRecipes(output, basePath + "biofuel/");
        addCrusherDewaxingRecipes(output, basePath + "dewax/");
        addCrusherStoneRecipes(output, basePath + "stone/");
        addCrusherCinnabarRecipes(output, basePath + "cinnabar/");
        addCrusherPackedIceRecipes(output, basePath + "packed_ice/");
        addCrusherSulfurRecipes(output, basePath + "sulfur/");
        addCrusherTuffRecipes(output, basePath + "tuff/");
        addCrusherDeepslateRecipes(output, basePath + "deepslate/");
        addCrusherBlackstoneRecipes(output, basePath + "blackstone/");
        addCrusherQuartzRecipes(output, basePath + "quartz/");
        addCrusherCalciteRecipes(output, basePath + "calcite/");
        addCrusherGraniteRecipes(output, basePath + "granite/");
        addCrusherDioriteRecipes(output, basePath + "diorite/");
        addCrusherAndesiteRecipes(output, basePath + "andesite/");
        addCrusherPrismarineRecipes(output, basePath + "prismarine/");
        addCrusherResinRecipes(output, basePath + "resin/");
        addCrusherStringRecipes(output, basePath + "string/");
        //Dripstone Block -> Pointed Dripstone
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DRIPSTONE_BLOCK),
                    template(BlockItemIds.POINTED_DRIPSTONE, 4)
              ).unlockedBy(hasCriterion(BlockItemIds.DRIPSTONE_BLOCK))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "pointed_dripstone_from_block");
        //Honecomb Block -> Honeycomb
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.HONEYCOMB_BLOCK),
                    template(ItemIds.HONEYCOMB, 4)
              ).unlockedBy(hasCriterion(BlockItemIds.HONEYCOMB_BLOCK))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "honeycomb_from_block");
        //Purpur Block -> Purpur Pillar
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PURPUR_PILLAR),
                    template(BlockItemIds.PURPUR_BLOCK)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.PURPUR_PILLAR))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "purpur_block_from_pillar");
        //Snow Bricks -> Snow Block
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SNOW_BRICKS),
                    template(BlockItemIds.SNOW_BLOCK)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("snow_block_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.SNOW_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_snow_block");
        //Charcoal -> Charcoal Dust
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemIds.CHARCOAL),
                    MekanismItems.CHARCOAL_DUST.asTemplate()
              ).unlockedBy(hasCriterion(ItemIds.CHARCOAL))
              .experience(0.1F / 4)
              .save(output, basePath + "charcoal_dust");
        //Cobblestone -> Gravel
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.COBBLESTONES_NORMAL),
                    template(BlockItemIds.GRAVEL)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy("has_cobblestone", has(Tags.BlockItems.COBBLESTONES_NORMAL))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cobblestone_to_gravel");
        //Flint -> Gunpowder
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemIds.FLINT),
                    template(ItemIds.GUNPOWDER)
              ).unlockedBy(hasCriterion(ItemIds.FLINT))
              .experience(0.1F)
              .save(output, basePath + "flint_to_gunpowder");
        //Gravel -> Sand
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.GRAVELS),
                    template(BlockItemIds.SAND)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy("has_gravel", has(Tags.BlockItems.GRAVELS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "gravel_to_sand");
        //Mud bricks -> packed mud
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.MUD_BRICKS),
                    template(BlockItemIds.PACKED_MUD)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.MUD_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "mud_bricks_to_packed");
        //Break music disc 5
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemIds.MUSIC_DISC_5),
                    template(ItemIds.DISC_FRAGMENT_5, 9)
              ).unlockedBy(hasCriterion(ItemIds.MUSIC_DISC_5))
              .experience(0.1F)
              .save(output, basePath + "break_disc_5");
        //Obsidian -> obsidian dust
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.OBSIDIANS_NORMAL),
                    MekanismItems.OBSIDIAN_DUST.asTemplate(4)
              ).unlockedBy("has_obsidian", has(Tags.BlockItems.OBSIDIANS_NORMAL))
              .experience(0.25F)
              .save(output, basePath + "obsidian_to_dust");
        //Blaze Rod -> blaze powder
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.Items.RODS_BLAZE),
                    template(ItemIds.BLAZE_POWDER, 4)
              ).category(CrushingBookCategory.EFFICIENCY)
              .unlockedBy("has_blaze_rod", has(Tags.Items.RODS_BLAZE))
              .experience(0.6F)
              .save(output, basePath + "blaze_rod");
        //Breeze Rod -> wind charge
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.Items.RODS_BREEZE),
                    template(ItemIds.WIND_CHARGE, 6)
              ).category(CrushingBookCategory.EFFICIENCY)
              .unlockedBy("has_breeze_rod", has(Tags.Items.RODS_BREEZE))
              .experience(0.6F)
              .save(output, basePath + "breeze_rod");
        //Blue Ice -> Ice Balls
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.BLUE_ICE),
                    template(ItemIds.ICE_BALL, 3)
              ).category(CrushingBookCategory.EFFICIENCY)
              .unlockedBy("has_ice", has(Tags.BlockItems.ICE))
              .experience(0.2F)
              .save(output, basePath + "ice_ball");
        //Bone -> bone meal
        final int BONEMEAL_FROM_BONE = 6;
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemIds.BONE),
                    template(ItemIds.BONE_MEAL, BONEMEAL_FROM_BONE)
              ).category(CrushingBookCategory.EFFICIENCY)
              .group(Mekanism.rl("bone_meal"))
              .unlockedBy(hasCriterion(ItemIds.BONE))
              .experience(0.2F)
              .save(output, basePath + "bone");
        //Bone block -> bone meal
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.STORAGE_BLOCKS_BONE_MEAL),
                    template(ItemIds.BONE_MEAL, 9)//must be the same as vanilla needs to make a block
              ).category(CrushingBookCategory.EFFICIENCY)
              .group(Mekanism.rl("bone_meal"))
              .unlockedBy("has_bone_block", has(Tags.BlockItems.STORAGE_BLOCKS_BONE_MEAL))
              .experience(0.25F)
              .save(output, basePath + "bone_block");
        //Red Sandstone -> Sand
        RecipeProviderUtil.addSandStoneToSandRecipe(output, this.items, basePath + "red_sandstone_to_sand", BlockItemIds.RED_SAND, Tags.BlockItems.SANDSTONE_RED_BLOCKS.item());
        //Sandstone -> Sand
        RecipeProviderUtil.addSandStoneToSandRecipe(output, this.items, basePath + "sandstone_to_sand", BlockItemIds.SAND, Tags.BlockItems.SANDSTONE_UNCOLORED_BLOCKS.item());
        //Soul Soil -> Soul Sand
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SOUL_SOIL),
                    template(BlockItemIds.SOUL_SAND)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.SOUL_SOIL))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "soul_soil_to_soul_sand");
        //Polished or Smooth Basalt -> Basalt
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items,
                          BlockItemIds.POLISHED_BASALT,
                          BlockItemIds.SMOOTH_BASALT
                    ),
                    template(BlockItemIds.BASALT)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.POLISHED_BASALT))
              .unlockedBy(hasCriterion(BlockItemIds.SMOOTH_BASALT))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "polished_or_smooth_basalt_to_basalt");
        //Chiseled Nether Bricks -> Nether Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_NETHER_BRICKS),
                    template(BlockItemIds.NETHER_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_NETHER_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_nether_bricks_to_nether_bricks");
        //Nether Bricks -> Cracked Nether Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.NETHER_BRICKS),
                    template(BlockItemIds.CRACKED_NETHER_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.NETHER_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "nether_bricks_to_cracked_nether_bricks");

        //Dried Ghast -> Ghast Tears
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DRIED_GHAST),
                    template(ItemIds.GHAST_TEAR, 3)
              ).category(CrushingBookCategory.EFFICIENCY)
              .unlockedBy(hasCriterion(BlockItemIds.DRIED_GHAST))
              .experience(0.65F)
              .save(output, basePath + "dried_ghast");
    }

    private void addCrusherStringRecipes(RecipeOutput output, String basePath) {
        //Wool -> String
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.WOOL),
                    template(BlockItemIds.TRIPWIRE, 4)
              ).group(Mekanism.rl("string"))
              .unlockedBy("has_wool", has(ItemTags.WOOL))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "from_wool");
        //Wool Slabs -> String
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.WOOL_SLABS),
                    template(BlockItemIds.TRIPWIRE, 2)
              ).group(Mekanism.rl("string"))
              .unlockedBy("has_wool", has(ItemTags.WOOL_SLABS))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "from_wool_slabs");
        //Wool Stairs -> String
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.WOOL_STAIRS),
                    template(BlockItemIds.TRIPWIRE, 6)
              ).group(Mekanism.rl("string"))
              .unlockedBy("has_wool", has(ItemTags.WOOL_STAIRS))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "from_wool_stairs");
        //Cushions -> String
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.CUSHIONS),
                    template(BlockItemIds.TRIPWIRE, 6)
              ).group(Mekanism.rl("string"))
              .unlockedBy("has_cushion", has(ItemTags.CUSHIONS))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "from_cushions");
    }

    private void addCrusherStoneRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.STONE, BlockFamilies.COBBLESTONE, "cobble_conversion", "to_cobblestone");
        //Chiseled Stone Bricks -> Stone Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_STONE_BRICKS),
                    template(BlockItemIds.STONE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("stone_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_STONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_bricks_to_bricks");
        //Stone Bricks -> Cracked Stone Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.STONE_BRICKS),
                    template(BlockItemIds.CRACKED_STONE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("cracked_stone_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.STONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_cracked_bricks");
        //Cracked Stone Bricks -> Stone
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_STONE_BRICKS),
                    template(BlockItemIds.STONE)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("stone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_STONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "from_cracked_bricks");
    }

    private void addCrusherCinnabarRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_CINNABAR, BlockFamilies.CINNABAR, "cinnabar_conversion", "from_polished");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.CINNABAR_BRICKS, BlockFamilies.POLISHED_CINNABAR, "polished_cinnabar_conversion", "bricks_to_polished");
        //Chiseled Cinnabar -> Cinnabar Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_CINNABAR),
                    template(BlockItemIds.CINNABAR_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("cinnabar_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_CINNABAR))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_brick");
    }

    private void addCrusherPackedIceRecipes(RecipeOutput output, String basePath) {
        //Packed Ice -> Icicles
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PACKED_ICE),
                    template(BlockItemIds.ICICLE, 4)
              ).unlockedBy(hasCriterion(BlockItemIds.PACKED_ICE))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "to_icicle");
        //Packed Ice Bricks -> Packed Ice
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PACKED_ICE_BRICKS),
                    template(BlockItemIds.PACKED_ICE)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("packed_ice_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.PACKED_ICE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "from_bricks");
        //Chiseled Packed Ice -> Packed Ice Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_PACKED_ICE),
                    template(BlockItemIds.PACKED_ICE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("packed_ice_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_PACKED_ICE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_bricks");
    }

    private void addCrusherSulfurRecipes(RecipeOutput output, String basePath) {
        int spikeRate = 1;
        int blockRate = 4 * spikeRate;
        int potentRate = 9 * blockRate;
        //Sulfur Spikes -> Sulfur Dust
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SULFUR_SPIKE),
                    MekanismItems.SULFUR_DUST.asTemplate(spikeRate)
              ).group(MekanismItems.SULFUR_DUST.getId())
              .unlockedBy(hasCriterion(BlockItemIds.SULFUR_SPIKE))
              .experience(0.45F)
              .save(output, basePath + "spike_to_dust");
        //Sulfur -> Sulfur Dust
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SULFUR),
                    MekanismItems.SULFUR_DUST.asTemplate(blockRate)
              ).group(MekanismItems.SULFUR_DUST.getId())
              .unlockedBy(hasCriterion(BlockItemIds.SULFUR))
              .experience(0.45F)
              .save(output, basePath + "to_dust");
        //Potent Sulfur -> Sulfur Dust
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.POTENT_SULFUR),
                    MekanismItems.SULFUR_DUST.asTemplate(potentRate)
              ).group(MekanismItems.SULFUR_DUST.getId())
              .unlockedBy(hasCriterion(BlockItemIds.POTENT_SULFUR))
              .experience(0.65F)
              .save(output, basePath + "potent_to_dust");

        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_SULFUR, BlockFamilies.SULFUR, "sulfur_conversion", "from_polished");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.SULFUR_BRICKS, BlockFamilies.POLISHED_SULFUR, "polished_sulfur_conversion", "bricks_to_polished");
        //Chiseled Sulfur -> Sulfur Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_SULFUR),
                    template(BlockItemIds.SULFUR_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("sulfur_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_SULFUR))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_brick");
    }

    private void addCrusherTuffRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_TUFF, BlockFamilies.TUFF, "tuff_conversion", "from_polished");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.TUFF_BRICKS, BlockFamilies.POLISHED_TUFF, "polished_tuff_conversion", "bricks_to_polished");
        //Chiseled Tuff -> Tuff Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_TUFF),
                    template(BlockItemIds.TUFF_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("tuff_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_TUFF))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "tuff_brick_conversion");
    }

    private void addCrusherDeepslateRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.DEEPSLATE, BlockFamilies.COBBLED_DEEPSLATE, "deepslate_cobble_conversion", "to_cobbled");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_DEEPSLATE, BlockFamilies.DEEPSLATE_BRICKS, "deepslate_brick_conversion", "polished_to_bricks");

        //Deepslate Bricks -> Cracked Deepslate Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DEEPSLATE_BRICKS),
                    template(BlockItemIds.CRACKED_DEEPSLATE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("cracked_deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.DEEPSLATE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_cracked_bricks");
        //Cracked Deepslate Bricks -> Deepslate Tiles
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_DEEPSLATE_BRICKS),
                    template(BlockItemIds.DEEPSLATE_TILES)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("deepslate_tile_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_DEEPSLATE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_bricks_to_tile");
        RecipeProviderUtil.addCrusherRecipeNoBase(output, basePath, items, BlockFamilies.DEEPSLATE_BRICKS, BlockFamilies.DEEPSLATE_TILES, "deepslate_tile_conversion", "bricks_to_tile");

        //Deepslate Tiles -> Cracked Deepslate Tiles
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DEEPSLATE_TILES),
                    template(BlockItemIds.CRACKED_DEEPSLATE_TILES)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("cracked_deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.DEEPSLATE_TILES))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "tile_to_cracked_tile");
        //Cracked Deepslate Tiles -> Chiseled Deepslate
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_DEEPSLATE_TILES),
                    template(BlockItemIds.CHISELED_DEEPSLATE)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_DEEPSLATE_TILES))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "cracked_tile_to_chiseled");
        RecipeProviderUtil.addCrusherRecipeNoBase(output, basePath, items, BlockFamilies.DEEPSLATE_TILES, BlockFamilies.COBBLED_DEEPSLATE, "deepslate_cobble_conversion", "tiles_to_cobbled");

        //Chiseled Deepslate -> Deepslate
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_DEEPSLATE),
                    template(BlockItemIds.DEEPSLATE)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("deepslate_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_DEEPSLATE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "from_chiseled");
    }

    private void addCrusherBlackstoneRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_BLACKSTONE, BlockFamilies.BLACKSTONE, "blackstone_conversion", "from_polished");
        //Chiseled Polished Blackstone Bricks -> Polished Blackstone Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_POLISHED_BLACKSTONE),
                    template(BlockItemIds.POLISHED_BLACKSTONE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("polished_blackstone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_POLISHED_BLACKSTONE))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_bricks_to_bricks");
        //Polished Blackstone Bricks -> Cracked Polished Blackstone Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.POLISHED_BLACKSTONE_BRICKS),
                    template(BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("cracked_blackstone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.POLISHED_BLACKSTONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_cracked_bricks");
        //Cracked Polished Blackstone Bricks -> Polished Blackstone
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS),
                    template(BlockItemIds.POLISHED_BLACKSTONE)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("polished_blackstone_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "from_cracked_bricks");
    }

    private void addCrusherQuartzRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.QUARTZ, BlockFamilies.SMOOTH_QUARTZ, "smooth_quartz_conversion", "to_smooth_quartz");
        //Smooth Quartz Block -> Quartz Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.SMOOTH_QUARTZ),
                    template(BlockItemIds.QUARTZ_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("quartz_brick_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.SMOOTH_QUARTZ))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "smooth_to_bricks");
        //Quartz Bricks -> Chiseled Quartz Block
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.QUARTZ_BRICKS),
                    template(BlockItemIds.CHISELED_QUARTZ_BLOCK)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("chiseled_quartz_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.QUARTZ_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "bricks_to_chiseled");
        //Chiseled Quartz Block -> Quartz Pillar
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_QUARTZ_BLOCK),
                    template(BlockItemIds.QUARTZ_PILLAR)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("quartz_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_QUARTZ_BLOCK))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_to_pillar");
        //Quartz Pillar -> Quartz Block
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.QUARTZ_PILLAR),
                    template(BlockItemIds.QUARTZ_BLOCK)
              ).category(CrushingBookCategory.BUILDING)
              .group(Mekanism.rl("quartz_conversion"))
              .unlockedBy(hasCriterion(BlockItemIds.QUARTZ_PILLAR))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "from_pillar");
    }

    private void addCrusherCalciteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_CALCITE, BlockFamilies.CALCITE, "calcite_conversion", "from_polished");
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_CALCITE_BRICKS, BlockFamilies.POLISHED_CALCITE, "polished_calcite_conversion", "bricks_to_polished");
    }

    private void addCrusherGraniteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_GRANITE, BlockFamilies.GRANITE, "granite_conversion", "from_polished");
    }

    private void addCrusherDioriteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_DIORITE, BlockFamilies.DIORITE, "diorite_conversion", "from_polished");
    }

    private void addCrusherAndesiteRecipes(RecipeOutput output, String basePath) {
        RecipeProviderUtil.addCrusherRecipe(output, basePath, items, BlockFamilies.POLISHED_ANDESITE, BlockFamilies.ANDESITE, "andesite_conversion", "from_polished");
    }

    private void addCrusherPrismarineRecipes(RecipeOutput output, String basePath) {
        //Prismarine -> Prismarine Shards
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE),
                    template(ItemIds.PRISMARINE_SHARD, 4)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_block");
        //Prismarine Slabs -> Prismarine Shards
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE_SLAB),
                    template(ItemIds.PRISMARINE_SHARD, 2)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE_SLAB))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_slabs");
        //Prismarine Stairs -> Prismarine Shards
        // Note: Uses 1 -> 4 as he stone cutter allows for one prismarine block to one step
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE_STAIRS),
                    template(ItemIds.PRISMARINE_SHARD, 4)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE_STAIRS))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_stairs");
        //Prismarine Wall -> Prismarine Shards
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE_WALL),
                    template(ItemIds.PRISMARINE_SHARD, 4)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE_WALL))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_wall");
        //Prismarine Brick -> Prismarine Shards
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE_BRICKS),
                    template(ItemIds.PRISMARINE_SHARD, 9)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE_BRICKS))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_brick");
        //Prismarine Brick Slabs -> Prismarine Shards
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE_BRICK_SLAB, 2),
                    template(ItemIds.PRISMARINE_SHARD, 9)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE_BRICK_SLAB))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_brick_slabs");
        //Prismarine Brick Stairs -> Prismarine Shards
        // Note: Uses 1 -> 9 as the stone cutter allows for one brick to one step
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.PRISMARINE_BRICK_STAIRS),
                    template(ItemIds.PRISMARINE_SHARD, 9)
              ).group(Mekanism.rl("prismarine_shards"))
              .unlockedBy(hasCriterion(BlockItemIds.PRISMARINE_BRICK_STAIRS))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "shard_from_brick_stairs");
    }

    private void addCrusherResinRecipes(RecipeOutput output, String basePath) {
        //Block of Resin -> Resin clumps
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.STORAGE_BLOCKS_RESIN),
                    template(BlockItemIds.RESIN_CLUMP, 9)
              ).unlockedBy("has_resin_block", has(Tags.BlockItems.STORAGE_BLOCKS_RESIN))
              .experience(UNPACKING_EXP)
              .save(output, basePath + "clump_from_block");
        //Resin Bricks -> Resin Blocks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.RESIN_BRICKS),
                    template(BlockItemIds.RESIN_BLOCK)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.RESIN_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "resin_bricks_to_block");
        //Chiseled Resin Bricks -> Resin Bricks
        ItemStackToItemStackRecipeBuilder.crushing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.CHISELED_RESIN_BRICKS),
                    template(BlockItemIds.RESIN_BRICKS)
              ).category(CrushingBookCategory.BUILDING)
              .unlockedBy(hasCriterion(BlockItemIds.CHISELED_RESIN_BRICKS))
              .experience(DECORATIVE_CONVERSION_EXP)
              .save(output, basePath + "chiseled_resin_bricks_to_bricks");
    }

    private void addCrusherDewaxingRecipes(RecipeOutput output, String basePath) {
        //Generate baseline recipes from de-waxing recipe set
        for (Map.Entry<Block, Block> entry : HoneycombItem.WAX_OFF_BY_BLOCK.get().entrySet()) {
            Block result = entry.getValue();
            String path = RegistryUtils.getPath(result);
            String group;
            //Note: This is post wax removal so we don't need to trim out wax from the name
            if (path.startsWith("oxidized_")) {
                group = "oxidized";
            } else if (path.startsWith("weathered_")) {
                group = "weathered";
            } else if (path.startsWith("exposed_")) {
                group = "exposed";
            } else {
                group = "unaffected";
            }
            ItemStackToItemStackRecipeBuilder.crushing(
                        IngredientCreatorAccess.item().from(entry.getKey()),
                        new ItemStackTemplate(result.asItem())
                  ).category(CrushingBookCategory.BUILDING)
                  .group(group)
                  .unlockedBy("has_axe", has(ItemTags.AXES))
                  .experience(DECORATIVE_CONVERSION_EXP)
                  .save(output, basePath + RegistryUtils.getPath(result));
        }
    }

    private void addCrusherBioFuelRecipes(RecipeOutput output, String basePath) {
        biofuel(output, basePath, "apple", 2, 1, ItemIds.APPLE);
        biofuel(output, basePath, "baked_potato", 2, 1, ItemIds.BAKED_POTATO);
        biofuel(output, basePath, "bamboo", 2, 1, BlockItemIds.BAMBOO);
        biofuel(output, basePath, "berries", 1, 1, Tags.Items.FOODS_BERRY);
        biofuel(output, basePath, "big_dripleaf", 2, 1, BlockItemIds.BIG_DRIPLEAF);
        biofuel(output, basePath, "bread", 4, 1, ItemIds.BREAD);
        biofuel(output, basePath, "bush", 1, 1, BlockItemIds.BUSH, BlockItemIds.RED_SHRUB);
        biofuel(output, basePath, "cactus_flower", 2, 1, BlockItemIds.CACTUS_FLOWER);
        biofuel(output, basePath, "cake", 6, 1, BlockItemIds.CAKE);
        biofuel(output, basePath, "carved_pumpkin", 2, 1, Tags.BlockItems.PUMPKINS_CARVED.item());//pumpkin minus 4 seeds (sawmill)
        biofuel(output, basePath, "crimson_roots", 1, 1, BlockItemIds.CRIMSON_ROOTS);
        biofuel(output, basePath, "cookie", 3, 4, ItemIds.COOKIE);
        //TODO - 1.21.1: Make our own tag that contains all of these
        biofuel(output, basePath, "crops_tags", 2, 1, Tags.Items.CROPS_CARROT, Tags.Items.CROPS_CACTUS, Tags.Items.CROPS_POTATO,
              Tags.Items.CROPS_WHEAT, Tags.Items.CROPS_BEETROOT, Tags.Items.CROPS_NETHER_WART, Tags.Items.CROPS_COCOA_BEAN);
        biofuel(output, basePath, "crops", 2, 1, ItemIds.POISONOUS_POTATO);
        biofuel(output, basePath, "dried_kelp", 1, 1, ItemIds.DRIED_KELP);
        biofuelBlock(output, basePath, "dried_kelp_block", 1, 1, Tags.BlockItems.STORAGE_BLOCKS_DRIED_KELP.item());
        biofuel(output, basePath, "fern", 2, 1, BlockItemIds.FERN);
        biofuel(output, basePath, "firefly_bush", 1, 1, BlockItemIds.FIREFLY_BUSH);
        biofuel(output, basePath, "fungus", 1, 1, BlockItemIds.CRIMSON_FUNGUS, BlockItemIds.WARPED_FUNGUS);
        biofuel(output, basePath, "glow_lichen", 1, 1, BlockItemIds.GLOW_LICHEN);
        biofuel(output, basePath, "hanging_roots", 1, 1, BlockItemIds.HANGING_ROOTS);
        biofuelBlock(output, basePath, "hay_block", 2, 1, Tags.BlockItems.STORAGE_BLOCKS_WHEAT.item());
        biofuelBlock(output, basePath, "straw_bed", 3, 2, BlockItemIds.STRAW_BED);
        biofuel(output, basePath, "kelp", 2, 1, BlockItemIds.KELP);
        biofuel(output, basePath, "large_fern", 3, 1, BlockItemIds.LARGE_FERN);
        //1:1 with leaves because they can be produced by smelting leaves
        biofuel(output, basePath, "leaf_litter", 1, 10, BlockItemIds.LEAF_LITTER);
        biofuel(output, basePath, "leaves", 1, 10, ItemTags.LEAVES);
        biofuel(output, basePath, "lily_pad", 1, 1, BlockItemIds.LILY_PAD);
        biofuel(output, basePath, "mangrove_roots", 1, 1, BlockItemIds.MANGROVE_ROOTS);
        biofuel(output, basePath, "melon", 6, 1, Tags.Items.CROPS_MELON);
        biofuel(output, basePath, "melon_slice", 1, 1, ItemIds.MELON_SLICE);
        biofuel(output, basePath, "moss_block", 2, 1, ItemTags.MOSS_BLOCKS);
        biofuel(output, basePath, "moss_carpet", 4, 3, BlockItemIds.MOSS_CARPET, BlockItemIds.PALE_MOSS_CARPET);
        biofuel(output, basePath, "mushroom_blocks", 4, 1, BlockItemIds.BROWN_MUSHROOM_BLOCK, BlockItemIds.RED_MUSHROOM_BLOCK, BlockItemIds.MUSHROOM_STEM);
        biofuel(output, basePath, "mushrooms", 1, 1, Tags.Items.MUSHROOMS);
        biofuel(output, basePath, "nether_sprouts", 1, 1, BlockItemIds.NETHER_SPROUTS);
        biofuelBlock(output, basePath, "nether_wart_block", 2, 1, BlockItemIds.NETHER_WART_BLOCK);
        biofuel(output, basePath, "pale_hanging_moss", 1, 1, BlockItemIds.PALE_HANGING_MOSS);
        biofuel(output, basePath, "pitcher_pod", 1, 1, BlockItemIds.PITCHER_CROP);
        final int pumpkinOutput = 6;
        biofuel(output, basePath, "pumpkin", pumpkinOutput, 1, Tags.Items.CROPS_PUMPKIN);
        biofuel(output, basePath, "pumpkin_pie", pumpkinOutput + 1, 1, ItemIds.PUMPKIN_PIE);
        biofuel(output, basePath, "rotten_flesh", 1, 1, ItemIds.ROTTEN_FLESH);
        biofuel(output, basePath, "saplings", 1, 1, ItemTags.SAPLINGS);
        biofuel(output, basePath, "sea_pickle", 1, 1, BlockItemIds.SEA_PICKLE);
        biofuel(output, basePath, "seagrass", 1, 1, BlockItemIds.SEAGRASS);
        biofuel(output, basePath, "seeds", 1, 1, Tags.Items.SEEDS);
        biofuel(output, basePath, "short_grass", 1, 1, BlockItemIds.SHORT_DRY_GRASS, BlockItemIds.SHORT_GRASS);
        biofuel(output, basePath, "shroomlight", 4, 1, BlockItemIds.SHROOMLIGHT);
        biofuel(output, basePath, "small_dripleaf", 1, 1, BlockItemIds.SMALL_DRIPLEAF);
        biofuel(output, basePath, "small_flowers", 1, 1, Tags.BlockItems.FLOWERS_SMALL.item());
        biofuel(output, basePath, "pink_petals", 1, 1, BlockItemIds.PINK_PETALS);//not in small_flowers tag
        biofuel(output, basePath, "spore_blossom", 2, 1, BlockItemIds.SPORE_BLOSSOM);
        biofuel(output, basePath, "sugar_cane", 1, 1, Tags.Items.CROPS_SUGAR_CANE);
        biofuel(output, basePath, "tall_flowers", 2, 1, Tags.BlockItems.FLOWERS_TALL.item());
        biofuel(output, basePath, "tall_grass", 2, 1, BlockItemIds.TALL_DRY_GRASS, BlockItemIds.TALL_GRASS);
        biofuel(output, basePath, "vines", 1, 1, BlockItemIds.VINE, BlockItemIds.TWISTING_VINES, BlockItemIds.WEEPING_VINES);
        biofuel(output, basePath, "warped_roots", 1, 1, BlockItemIds.WARPED_ROOTS);
        biofuel(output, basePath, "warped_wart_block", 4, 1, BlockItemIds.WARPED_WART_BLOCK);
        biofuel(output, basePath, "wildflowers", 1, 1, BlockItemIds.WILDFLOWERS);//not in small_flowers tag
    }

    @SafeVarargs
    private void biofuel(RecipeOutput output, String basePath, String filename, int countOutput, int countInput, ResourceKey<Item>... items) {
        biofuel(output, basePath, filename, MekanismItems.BIO_FUEL, countOutput, countInput, items);
    }

    @SafeVarargs
    private void biofuel(RecipeOutput output, String basePath, String filename, Holder<Item> bioFuelType, int countOutput, int countInput, ResourceKey<Item>... items) {
        biofuel(output, basePath, filename, bioFuelType, countOutput, IngredientCreatorAccess.item().from(this.items, countInput, items), Arrays.stream(items).map(this::hasCriterion));
    }

    private void biofuel(RecipeOutput output, String basePath, String filename, int countOutput, int countInput, BlockItemId... items) {
        biofuel(output, basePath, filename, MekanismItems.BIO_FUEL, countOutput, countInput, items);
    }

    private void biofuelBlock(RecipeOutput output, String basePath, String filename, int countOutput, int countInput, BlockItemId... items) {
        biofuel(output, basePath, filename, MekanismBlocks.BIO_FUEL_BLOCK.getItemHolder(), countOutput, countInput, items);
    }

    private void biofuel(RecipeOutput output, String basePath, String filename, Holder<Item> bioFuelType, int countOutput, int countInput, BlockItemId... items) {
        biofuel(output, basePath, filename, bioFuelType, countOutput, IngredientCreatorAccess.item().from(this.items, countInput, items), Arrays.stream(items).map(this::hasCriterion));
    }

    @SafeVarargs
    private void biofuelBlock(RecipeOutput output, String basePath, String filename, int countOutput, int countInput, TagKey<Item>... tag) {
        biofuel(output, basePath, filename, MekanismBlocks.BIO_FUEL_BLOCK.getItemHolder(), countOutput, countInput, tag);
    }

    @SafeVarargs
    private void biofuel(RecipeOutput output, String basePath, String filename, int countOutput, int countInput, TagKey<Item>... tag) {
        biofuel(output, basePath, filename, MekanismItems.BIO_FUEL, countOutput, countInput, tag);
    }

    @SafeVarargs
    private void biofuel(RecipeOutput output, String basePath, String filename, Holder<Item> bioFuelType, int countOutput, int countInput, TagKey<Item>... tags) {
        biofuel(output, basePath, filename, bioFuelType, countOutput, IngredientCreatorAccess.item().from(this.items, countInput, Arrays.asList(tags)),
              Arrays.stream(tags).map(tag -> new RecipeCriterion("has_" + tag.location().getPath(), has(tag))));
    }

    private void biofuel(RecipeOutput output, String basePath, String filename, Holder<Item> bioFuelType, int countOutput, ItemStackIngredient input,
          Stream<RecipeCriterion> criteria) {
        ItemStackToItemStackRecipeBuilder.crushing(
                    input,
                    new ItemStackTemplate(bioFuelType, countOutput)
              ).group(bioFuelType.key())
              .unlockedBy(criteria)
              .experience(0.15F)
              .save(output, basePath + filename);
    }
}