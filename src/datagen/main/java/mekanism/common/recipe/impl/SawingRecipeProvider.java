package mekanism.common.recipe.impl;

import mekanism.api.chemical.Chemical;
import mekanism.api.datagen.recipe.builder.SawmillRecipeBuilder;
import mekanism.api.recipes.book.SawingBookCategory;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;
import mekanism.common.recipe.RecipeProviderUtil;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;

public class SawingRecipeProvider extends BaseSubRecipeProvider {

    /// Mirrors what vanilla uses for "uncrafting" and smelting into nuggets
    public static final float UNCRAFTING_EXP = 0.1F;

    SawingRecipeProvider(HolderGetter<Item> items, HolderGetter<Fluid> fluids, HolderGetter<Chemical> chemicals) {
        super(items, fluids, chemicals);
    }

    @Override
    public void addRecipes(RecipeOutput output) {
        String basePath = "sawing/";
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.ACACIA_PLANKS, ItemIds.ACACIA_BOAT, ItemIds.ACACIA_CHEST_BOAT,
              ItemTags.ACACIA_LOGS, BlockItemIds.ACACIA_SHELF, WoodType.ACACIA);
        //Note: We intentionally do not treat bamboo mosaic as wood as vanilla doesn't seem to do so anywhere
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.BAMBOO_PLANKS, ItemIds.BAMBOO_RAFT, ItemIds.BAMBOO_CHEST_RAFT,
              null, BlockItemIds.BAMBOO_SHELF, WoodType.BAMBOO);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.BIRCH_PLANKS, ItemIds.BIRCH_BOAT, ItemIds.BIRCH_CHEST_BOAT,
              ItemTags.BIRCH_LOGS, BlockItemIds.BIRCH_SHELF, WoodType.BIRCH);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.CHERRY_PLANKS, ItemIds.CHERRY_BOAT, ItemIds.CHERRY_CHEST_BOAT,
              ItemTags.CHERRY_LOGS, BlockItemIds.CHERRY_SHELF, WoodType.CHERRY);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.DARK_OAK_PLANKS, ItemIds.DARK_OAK_BOAT,
              ItemIds.DARK_OAK_CHEST_BOAT, ItemTags.DARK_OAK_LOGS, BlockItemIds.DARK_OAK_SHELF, WoodType.DARK_OAK);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.JUNGLE_PLANKS, ItemIds.JUNGLE_BOAT, ItemIds.JUNGLE_CHEST_BOAT,
              ItemTags.JUNGLE_LOGS, BlockItemIds.JUNGLE_SHELF, WoodType.JUNGLE);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.MANGROVE_PLANKS, ItemIds.MANGROVE_BOAT,
              ItemIds.MANGROVE_CHEST_BOAT, ItemTags.MANGROVE_LOGS, BlockItemIds.MANGROVE_SHELF, WoodType.MANGROVE);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.OAK_PLANKS, ItemIds.OAK_BOAT, ItemIds.OAK_CHEST_BOAT,
              ItemTags.OAK_LOGS, BlockItemIds.OAK_SHELF, WoodType.OAK);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.PALE_OAK_PLANKS, ItemIds.PALE_OAK_BOAT,
              ItemIds.PALE_OAK_CHEST_BOAT, ItemTags.PALE_OAK_LOGS, BlockItemIds.PALE_OAK_SHELF, WoodType.PALE_OAK);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.POPLAR_PLANKS, ItemIds.POPLAR_BOAT,
              ItemIds.POPLAR_CHEST_BOAT, ItemTags.POPLAR_LOGS, BlockItemIds.POPLAR_SHELF, WoodType.POPLAR);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.SPRUCE_PLANKS, ItemIds.SPRUCE_BOAT, ItemIds.SPRUCE_CHEST_BOAT,
              ItemTags.SPRUCE_LOGS, BlockItemIds.SPRUCE_SHELF, WoodType.SPRUCE);

        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.CRIMSON_PLANKS, null, null, ItemTags.CRIMSON_STEMS,
              BlockItemIds.CRIMSON_SHELF, WoodType.CRIMSON);
        RecipeProviderUtil.addPrecisionSawmillWoodTypeRecipes(output, this.items, basePath, BlockFamilies.WARPED_PLANKS, null, null, ItemTags.WARPED_STEMS,
              BlockItemIds.WARPED_SHELF, WoodType.WARPED);

        addBeds(output, basePath + "bed/");
        //Barrel
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.BARREL),
                    template(BlockItemIds.OAK_PLANKS, 7)
              ).group(Mekanism.rl("planks_only"))
              .unlockedBy(hasCriterion(BlockItemIds.BARREL))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "barrel");
        //Bookshelf
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.BOOKSHELVES),
                    template(BlockItemIds.OAK_PLANKS, 6),
                    template(ItemIds.BOOK, 3),
                    0.95
              ).group(Mekanism.rl("planks_and_book"))
              .unlockedBy("has_bookshelf", has(Tags.BlockItems.BOOKSHELVES))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "bookshelf");
        //Chiseled Bookshelf
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.CHISELED_BOOKSHELF),
                    template(BlockItemIds.OAK_PLANKS, 6),
                    template(BlockItemIds.OAK_SLAB, 3),
                    0.75
              ).unlockedBy(hasCriterion(BlockItemIds.CHISELED_BOOKSHELF))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "chiseled_bookshelf");
        //Chest
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.CHEST),
                    template(BlockItemIds.OAK_PLANKS, 8)
              ).group(Mekanism.rl("planks_only"))
              .unlockedBy(hasCriterion(BlockItemIds.CHEST))
              .experience(0.1F)
              .save(output, basePath + "chest");
        //Composter
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.COMPOSTER),
                    template(BlockItemIds.OAK_SLAB, 7)
              ).unlockedBy(hasCriterion(BlockItemIds.COMPOSTER))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "composter");
        //Crafting table
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.CRAFTING_TABLE),
                    template(BlockItemIds.OAK_PLANKS, 4)
              ).group(Mekanism.rl("planks_only"))
              .unlockedBy(hasCriterion(BlockItemIds.CRAFTING_TABLE))
              .experience(0.1F)
              .save(output, basePath + "crafting_table");
        //Fences
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, Tags.BlockItems.FENCES_WOODEN),
                    template(ItemIds.STICK, 3)
              ).group(Mekanism.rl("sticks_only"))
              .unlockedBy("has_fence", has(Tags.BlockItems.FENCES_WOODEN))
              .experience(0.1F)
              .save(output, basePath + "fences");
        //Item Frame
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, ItemIds.ITEM_FRAME),
                    template(ItemIds.STICK, 8),
                    template(ItemIds.LEATHER),
                    0.9
              ).unlockedBy(hasCriterion(ItemIds.ITEM_FRAME))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "item_frame");
        //Jukebox
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.JUKEBOX),
                    template(BlockItemIds.OAK_PLANKS, 8),
                    template(ItemIds.DIAMOND),
                    0.95
              ).unlockedBy(hasCriterion(BlockItemIds.JUKEBOX))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "jukebox");
        //Ladder
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.LADDER, 3),
                    template(ItemIds.STICK, 7)
              ).group(Mekanism.rl("sticks_only"))
              .unlockedBy(hasCriterion(BlockItemIds.LADDER))
              .experience(0.1F)
              .save(output, basePath + "ladder");
        //Lectern
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.LECTERN),
                    template(BlockItemIds.OAK_PLANKS, 8),
                    template(ItemIds.BOOK, 3),
                    0.95
              ).group(Mekanism.rl("planks_and_book"))
              .unlockedBy(hasCriterion(BlockItemIds.LECTERN))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "lectern");
        //Note block
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.NOTE_BLOCK),
                    template(BlockItemIds.OAK_PLANKS, 8),
                    template(BlockItemIds.REDSTONE_DUST),
                    0.9
              ).unlockedBy(hasCriterion(BlockItemIds.NOTE_BLOCK))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "note_block");
        //Melons
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.MELON),
                    template(ItemIds.MELON_SLICE, 9)
              ).category(SawingBookCategory.FOOD)
              .unlockedBy(hasCriterion(BlockItemIds.MELON))
              .experience(0.3F)
              .save(output, basePath + "melon");
        //Planks
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.PLANKS),
                    template(ItemIds.STICK, 6),
                    MekanismItems.SAWDUST.asTemplate(),
                    0.25
              ).group(Mekanism.rl("sticks_and_dust"))
              .unlockedBy("has_plank", has(ItemTags.PLANKS))
              .experience(0.1F)
              .save(output, basePath + "planks");
        //Pumpkin
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, Tags.BlockItems.PUMPKINS_NORMAL),
                    template(BlockItemIds.CARVED_PUMPKIN),
                    template(BlockItemIds.PUMPKIN_CROP, 4),
                    1
              ).category(SawingBookCategory.FOOD)
              .unlockedBy("has_pumpkin", has(Tags.BlockItems.PUMPKINS_NORMAL))
              .experience(0.3F)
              .save(output, basePath + "pumpkin");
        //Redstone torch
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.REDSTONE_TORCH),
                    template(ItemIds.STICK),
                    template(BlockItemIds.REDSTONE_DUST),
                    0.9
              ).unlockedBy(hasCriterion(BlockItemIds.REDSTONE_TORCH))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "redstone_torch");
        //Slabs
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.WOODEN_SLABS),
                    template(ItemIds.STICK, 3),
                    MekanismItems.SAWDUST.asTemplate(),
                    0.125
              ).group(Mekanism.rl("sticks_and_dust"))
              .unlockedBy("has_slab", has(ItemTags.WOODEN_SLABS))
              .experience(0.1F)
              .save(output, basePath + "slabs");
        //Stairs
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.WOODEN_STAIRS),
                    template(ItemIds.STICK, 9),
                    MekanismItems.SAWDUST.asTemplate(),
                    0.375
              ).group(Mekanism.rl("sticks_and_dust"))
              .unlockedBy("has_stairs", has(ItemTags.WOODEN_STAIRS))
              .experience(0.1F)
              .save(output, basePath + "stairs");
        //Stick
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, Tags.Items.RODS_WOODEN),
                    MekanismItems.SAWDUST.asTemplate()
              ).unlockedBy("has_stick", has(Tags.Items.RODS_WOODEN))
              .experience(0.1F)
              .save(output, basePath + "stick");
        //Buttons
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, ItemTags.WOODEN_BUTTONS),
                    MekanismItems.SAWDUST.asTemplate(),
                    MekanismItems.SAWDUST.asTemplate(),
                    0.25
              ).unlockedBy("has_button", has(ItemTags.WOODEN_BUTTONS))
              .experience(0.1F)
              .save(output, basePath + "button");
        //Signs
        SawmillRecipeBuilder.sawing(
                    //Note: We use the signs tag as vanilla only adds wood signs to it and also adds a burn time for things in this tag
                    // as the only usage of the item tag, so it seems safe to assume any added ones are likely to be burnable
                    IngredientCreatorAccess.item().from(this.items, ItemTags.SIGNS),
                    template(ItemIds.STICK, 3),
                    MekanismItems.SAWDUST.asTemplate(),
                    0.25
              ).group(Mekanism.rl("sticks_and_dust"))
              .unlockedBy("has_sign", has(ItemTags.SIGNS))
              .experience(0.1F)
              .save(output, basePath + "sign");
        //Torch
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.TORCH, 4),
                    template(ItemIds.STICK),
                    template(ItemIds.COAL),
                    0.9
              ).unlockedBy(hasCriterion(BlockItemIds.TORCH))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "torch");
        //Soul Torch
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.SOUL_TORCH, 4),
                    template(BlockItemIds.TORCH, 4),
                    template(BlockItemIds.SOUL_SOIL),
                    0.8
              ).unlockedBy(hasCriterion(BlockItemIds.SOUL_TORCH))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "soul_torch");
        //Trapped chest
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.TRAPPED_CHEST),
                    template(BlockItemIds.OAK_PLANKS, 8),
                    template(BlockItemIds.TRIPWIRE_HOOK),
                    0.75
              ).unlockedBy(hasCriterion(BlockItemIds.TRAPPED_CHEST))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "trapped_chest");
        //Bamboo block
        SawmillRecipeBuilder.sawing(
                    //Note: We don't use the tag as turning stripped bamboo back into regular bamboo makes no sense
                    IngredientCreatorAccess.item().from(items, BlockItemIds.BAMBOO_BLOCK),
                    template(BlockItemIds.BAMBOO, 9)
              ).unlockedBy(hasCriterion(BlockItemIds.BAMBOO_BLOCK))
              .experience(0.1F)
              .save(output, basePath + "bamboo_block");
        //Creaking heart
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.CREAKING_HEART),
                    template(BlockItemIds.PALE_OAK_LOG, 2),
                    template(BlockItemIds.RESIN_BLOCK),
                    0.9
              ).unlockedBy(hasCriterion(BlockItemIds.CREAKING_HEART))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "creaking_heart");
        //Dried Ghast -> Ghast Tears
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(this.items, BlockItemIds.DRIED_GHAST),
                    template(ItemIds.GHAST_TEAR, 2),
                    template(ItemIds.GHAST_TEAR, 3),
                    0.33
              ).unlockedBy(hasCriterion(BlockItemIds.DRIED_GHAST))
              .experience(0.8F)
              .save(output, basePath + "dried_ghast");
        //Saddle
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, ItemIds.SADDLE),
                    template(ItemIds.LEATHER, 3),
                    template(ItemIds.IRON_INGOT),
                    0.05
              ).unlockedBy(hasCriterion(ItemIds.SADDLE))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "saddle");
    }

    private void addBeds(RecipeOutput output, String basePath) {
        ColorCollection.VALUES.forEach(color -> SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.BED.pick(color)),
                    template(BlockItemIds.OAK_PLANKS, 3),
                    template(BlockItemIds.WOOL.pick(color), 3),
                    0.9
              ).group(Mekanism.rl("bed"))
              .unlockedBy("has_bed", has(BlockItemIds.BED.pick(color)))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + color));
        SawmillRecipeBuilder.sawing(
                    IngredientCreatorAccess.item().from(items, BlockItemIds.STRAW_BED),
                    template(ItemIds.WHEAT, 6),
                    template(ItemIds.WHEAT),
                    0.75
              ).unlockedBy("has_bed", has(BlockItemIds.STRAW_BED))
              .experience(UNCRAFTING_EXP)
              .save(output, basePath + "straw");
    }
}