package mekanism.client.recipe_viewer.jei;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import mekanism.api.IMekanismAccess;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.text.IHasTranslationKey;
import mekanism.client.recipe_viewer.alias.RVAliasHelper;
import mekanism.common.Mekanism;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.fluids.FluidStack;

public class JEIAliasHelper implements RVAliasHelper<ItemStack, FluidStack, ChemicalStack> {

    private static final Function<ItemStack, String> ITEM_TO_STRING = stack -> stack.getItem().toString();
    private static final Function<FluidStack, String> FLUID_TO_STRING = stack -> stack.getFluid().toString();
    private static final Function<ChemicalStack, String> CHEMICAL_TO_STRING = stack -> stack.typeHolder().getRegisteredName();

    private final IIngredientAliasRegistration registration;

    public JEIAliasHelper(IIngredientAliasRegistration registration) {
        this.registration = registration;
    }

    @Override
    public HolderLookup.Provider registries() {
        return Objects.requireNonNull(Minecraft.getInstance().level, "Level should be present during jei alias mapping").registryAccess();
    }

    @Override
    public ItemStack ingredient(ItemStack item) {
        return item;
    }

    @Override
    public ItemStack itemIngredient(Holder<Item> item) {
        return new ItemStack(item);
    }

    @Override
    public List<ItemStack> itemTagContents(TagKey<Item> tag) {
        return tagContents(BuiltInRegistries.ITEM, tag, ItemStack::new);
    }

    @Override
    public FluidStack fluidIngredient(Holder<Fluid> fluid) {
        return new FluidStack(fluid, FluidInstance.BUCKET_VOLUME);
    }

    @Override
    public FluidStack ingredient(FluidStack fluid) {
        return fluid;
    }

    @Override
    public List<FluidStack> fluidTagContents(TagKey<Fluid> tag) {
        return tagContents(BuiltInRegistries.FLUID, tag, holder -> new FluidStack(holder, FluidInstance.BUCKET_VOLUME));
    }

    @Override
    public ChemicalStack chemicalIngredient(Holder<Chemical> chemical) {
        return new ChemicalStack(chemical, FluidInstance.BUCKET_VOLUME);
    }

    @Override
    public List<ChemicalStack> chemicalTagContents(TagKey<Chemical> tag) {
        return registries().get(tag)
              .stream()
              .flatMap(HolderSet::stream)
              .map(holder -> new ChemicalStack(holder, FluidInstance.BUCKET_VOLUME))
              .toList();
    }

    private <TYPE, STACK> List<STACK> tagContents(Registry<TYPE> registry, TagKey<TYPE> tag, Function<Holder<TYPE>, STACK> stackFunction) {
        return registry.get(tag)
              .stream()
              .flatMap(HolderSet::stream)
              .map(stackFunction)
              .toList();
    }

    @Override
    public void addItemHolderAliases(Collection<? extends Holder<Item>> items, IHasTranslationKey... aliases) {
        addRawAliases(VanillaTypes.ITEM_STACK, items.stream().map(Holder::value).toList(), aliases);
    }

    @Override
    public void addItemAliases(List<ItemStack> stacks, IHasTranslationKey... aliases) {
        addAliases(VanillaTypes.ITEM_STACK, stacks, ITEM_TO_STRING, aliases);
    }

    @Override
    public void addFluidHolderAliases(Collection<? extends Holder<Fluid>> fluids, IHasTranslationKey... aliases) {
        addRawAliases(NeoForgeTypes.FLUID_STACK, fluids.stream().map(Holder::value).toList(), aliases);
    }

    @Override
    public void addFluidAliases(List<FluidStack> stacks, IHasTranslationKey... aliases) {
        addAliases(NeoForgeTypes.FLUID_STACK, stacks, FLUID_TO_STRING, aliases);
    }

    @Override
    public void addChemicalAliases(List<ChemicalStack> stacks, IHasTranslationKey... aliases) {
        addAliases(IMekanismAccess.INSTANCE.jeiHelper().getChemicalIngredientType(), stacks, CHEMICAL_TO_STRING, aliases);
    }

    private <INGREDIENT> void addAliases(IIngredientType<INGREDIENT> type, List<INGREDIENT> stacks, Function<INGREDIENT, String> ingredientToString,
          IHasTranslationKey... aliases) {
        if (aliases.length == 0) {
            Mekanism.logger.warn("Expected to have at least one alias for ingredients of type: {}. Ingredients: {}", type.getUid(), stacks.stream()
                  .map(ingredientToString)
                  .collect(Collectors.joining(", "))
            );
        } else {
            List<String> aliasesAsString = Arrays.stream(aliases)
                  .map(IHasTranslationKey::getTranslationKey)
                  .toList();
            registration.addAliases(type, stacks, aliasesAsString);
        }
    }

    private <TYPE, INGREDIENT> void addRawAliases(IIngredientTypeWithSubtypes<TYPE, INGREDIENT> type, List<TYPE> raw, IHasTranslationKey... aliases) {
        if (aliases.length == 0) {
            Mekanism.logger.warn("Expected to have at least one alias for raw ingredients of type: {}. Ingredients: {}", type.getUid(), raw.stream()
                  .map(Object::toString)
                  .collect(Collectors.joining(", "))
            );
        } else {
            List<String> aliasesAsString = Arrays.stream(aliases)
                  .map(IHasTranslationKey::getTranslationKey)
                  .toList();
            for (TYPE baseIngredient : raw) {
                registration.addAliases(type, baseIngredient, aliasesAsString);
            }
        }
    }
}