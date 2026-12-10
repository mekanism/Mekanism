package mekanism.common.recipe.impl;

import mekanism.api.chemical.Chemical;
import mekanism.api.datagen.recipe.builder.FluidToFluidRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.tags.MekanismTags;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;

class EvaporatingRecipeProvider extends BaseSubRecipeProvider {

    EvaporatingRecipeProvider(HolderGetter<Item> items, HolderGetter<Fluid> fluids, HolderGetter<Chemical> chemicals) {
        super(items, fluids, chemicals);
    }

    @Override
    public void addRecipes(RecipeOutput output) {
        String basePath = "evaporating/";
        //Brine
        FluidToFluidRecipeBuilder.evaporating(
                    IngredientCreatorAccess.fluid().from(fluids, FluidIds.WATER, 10),
                    MekanismFluids.BRINE.asTemplate(1)
              ).unlockedBy("in_water", RecipeProvider.insideOf(Blocks.WATER))
              .minisculeExperience(0.1F)
              .save(output, basePath + "brine");
        //Lithium
        FluidToFluidRecipeBuilder.evaporating(
                    IngredientCreatorAccess.fluid().from(fluids, MekanismTags.Fluids.BRINE, 10),
                    MekanismFluids.LITHIUM.asTemplate(1)
              ).unlockedBy("has_salt", has(MekanismTags.Items.DUSTS_SALT))
              .unlockedBy("in_brine", RecipeProvider.insideOf(MekanismFluids.BRINE.getBlock()))
              .minisculeExperience(0.15F)
              .save(output, basePath + "lithium");
    }
}