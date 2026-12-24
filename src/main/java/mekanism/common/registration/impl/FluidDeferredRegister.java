package mekanism.common.registration.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.UnaryOperator;
import mekanism.common.base.IChemicalConstant;
import mekanism.common.fluid.MekanismFluid;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

public class FluidDeferredRegister {

    public static Fluid.Properties getMekBaseBuilder() {
        //TODO - 1.19: Decide on if we should have any of our fluids vaporize on placement
        return Fluid.Properties.of()
              //TODO - 26.3: Should we set the path type, and also re-evaluate the motion scale
              //.pathType(null)
              //.adjacentPathType(null)
              .soundEvent(SoundEvents.BUCKET_FILL)
              .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
              //Mirror vanilla water and lava
              .explosionResistance(100);
    }

    private final DeferredRegister<Fluid> fluidRegister;
    private final DeferredRegister<Block> blockRegister;
    private final ItemDeferredRegister itemRegister;
    private final List<FluidRegistryObject<MekanismFluid, LiquidBlock, ? extends BucketItem>> allRegistered = new ArrayList<>();

    public FluidDeferredRegister(String modid) {
        blockRegister = DeferredRegister.create(Registries.BLOCK, modid);
        fluidRegister = DeferredRegister.create(Registries.FLUID, modid);
        //Note: We use our own deferred register so that we also can automatically attach any capability aware buckets we register
        itemRegister = new ItemDeferredRegister(modid);
    }

    public FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> registerLiquidChemical(IChemicalConstant constants) {
        return register(constants.key().identifier().getPath(), BucketItem::new, properties -> properties.lightEmission(constants.lightLevel()), constants.color(), constants);
    }

    public FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> register(String name, int tint) {
        return register(name, UnaryOperator.identity(), tint);
    }

    public FluidRegistryObject<MekanismFluid, LiquidBlock, BucketItem> register(String name, UnaryOperator<Fluid.Properties> properties, int tint) {
        return register(name, BucketItem::new, properties, tint);
    }

    public <BUCKET extends BucketItem> FluidRegistryObject<MekanismFluid, LiquidBlock, BUCKET> register(String name, BucketCreator<BUCKET> bucketCreator,
          UnaryOperator<Fluid.Properties> fluidProperties, int tint) {
        return register(name, bucketCreator, fluidProperties, tint, null);
    }

    @Deprecated
    public <BUCKET extends BucketItem> FluidRegistryObject<MekanismFluid, LiquidBlock, BUCKET> register(String name, BucketCreator<BUCKET> bucketCreator,
          UnaryOperator<Fluid.Properties> fluidProperties, int tint, @Nullable IChemicalConstant chemicalConstant) {
        DeferredHolder<Fluid, MekanismFluid> fluid = fluidRegister.register(name, rl -> new MekanismFluid(fluidProperties.apply(getMekBaseBuilder())
              //Set the translation string to the same as the block (we rely on the implementation detail that we make our fluid type's name is the same as the block's)
              .descriptionId(rl.toLanguageKey("block"))
              .bucketItem(ResourceKey.create(Registries.ITEM, rl.withSuffix("_bucket"))),
              DeferredHolder.create(Registries.BLOCK, rl),
              chemicalConstant
        ));
        ItemRegistryObject<BUCKET> bucket = itemRegister.registerItem(name + "_bucket", itemProperties -> bucketCreator.create(fluid.get(), itemProperties
              .stacksTo(1)
              .craftRemainder(Items.BUCKET)
              .dispensed(DispenseBehaviorIds.FILLED_BUCKET)
        ));
        //Note: The block properties used here is a copy of the ones for water
        DeferredHolder<Block, LiquidBlock> block = blockRegister.register(name, key -> new LiquidBlock(fluid.get(), BlockBehaviour.Properties.of()
              .setId(ResourceKey.create(blockRegister.getRegistryKey(), key))
              .mapColor(getClosestColor(tint))
              .replaceable()
              .noCollision()
              .strength(100.0F)
              .pushReaction(PushReaction.POPPED)
              .noLootTable()
              .liquid()
              .noSound()
        ));
        FluidRegistryObject<MekanismFluid, LiquidBlock, BUCKET> registryObject = new FluidRegistryObject<>(fluid, bucket, block, tint);
        allRegistered.add(registryObject);
        return registryObject;
    }

    public static MapColor getClosestColor(int tint) {
        if (tint == CommonColors.WHITE) {
            return MapColor.NONE;
        }
        int red = ARGB.red(tint);
        int green = ARGB.green(tint);
        int blue = ARGB.blue(tint);
        MapColor color = MapColor.NONE;
        double minDistance = Double.MAX_VALUE;
        for (MapColor toTest : MapColor.MATERIAL_COLORS) {
            if (toTest != null && toTest != MapColor.NONE) {
                int testRed = ARGB.red(toTest.col);
                int testGreen = ARGB.green(toTest.col);
                int testBlue = ARGB.blue(toTest.col);
                double distanceSquare = perceptualColorDistanceSquared(red, green, blue, testRed, testGreen, testBlue);
                if (distanceSquare < minDistance) {
                    minDistance = distanceSquare;
                    color = toTest;
                }
            }
        }
        return color;
    }

    /// [Color Metric](http://www.compuphase.com/cmetric.htm) [Stack Overflow](http://stackoverflow.com/a/6334454)
    ///
    /// {@return 0 for equal colors, nonzero for colors that look different. The return value is farther from 0 the more different the colors look}
    private static double perceptualColorDistanceSquared(int red1, int green1, int blue1, int red2, int green2, int blue2) {
        int redMean = (red1 + red2) >> 1;
        int r = red1 - red2;
        int g = green1 - green2;
        int b = blue1 - blue2;
        return (((512 + redMean) * r * r) >> 8) + 4 * g * g + (((767 - redMean) * b * b) >> 8);
    }

    public void register(IEventBus bus) {
        blockRegister.register(bus);
        fluidRegister.register(bus);
        itemRegister.register(bus);
    }

    public Collection<DeferredHolder<Fluid, ? extends Fluid>> getFluidEntries() {
        return fluidRegister.getEntries();
    }

    public Collection<DeferredHolder<Block, ? extends Block>> getBlockEntries() {
        return blockRegister.getEntries();
    }

    public Collection<DeferredHolder<Item, ? extends Item>> getBucketEntries() {
        return itemRegister.getEntries();
    }

    public Collection<FluidRegistryObject<MekanismFluid, LiquidBlock, ? extends BucketItem>> getEntries() {
        return allRegistered;
    }

    @FunctionalInterface
    public interface BucketCreator<BUCKET extends BucketItem> {

        BUCKET create(Fluid fluid, Properties builder);
    }
}