package mekanism.common.registration.impl;

import mekanism.api.text.IHasTextComponent;
import mekanism.api.text.IHasTranslationKey;
import mekanism.common.Mekanism;
import mekanism.common.registration.MekanismDeferredHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public class FluidRegistryObject<FLUID extends Fluid, BLOCK extends LiquidBlock, BUCKET extends BucketItem> extends MekanismDeferredHolder<Fluid, FLUID>
      implements IHasTextComponent, IHasTranslationKey {

    private static final Identifier LIQUID = Mekanism.rl("mek_liquid/liquid");
    private static final Identifier LIQUID_FLOW = Mekanism.rl("mek_liquid/liquid_flow");

    private final ItemRegistryObject<BUCKET> bucket;
    private final DeferredHolder<Block, BLOCK> block;
    private final int tint;
    private Identifier stillTexture = LIQUID;
    private Identifier flowingTexture = LIQUID_FLOW;

    FluidRegistryObject(DeferredHolder<Fluid, FLUID> fluid, ItemRegistryObject<BUCKET> bucket, DeferredHolder<Block, BLOCK> block, int tint) {
        super(fluid.key().registryKey(), fluid.key().identifier());
        this.bucket = bucket;
        this.block = block;
        this.tint = tint;
    }

    public BLOCK getBlock() {
        return block.get();
    }

    public ItemRegistryObject<BUCKET> getBucket() {
        return bucket;
    }

    public FluidResource asResource() {
        return FluidResource.of(this);
    }

    public FluidStack asStack(int amount) {
        return new FluidStack(get(), amount);
    }

    public FluidStackTemplate asTemplate(int amount) {
        return new FluidStackTemplate(this, amount);
    }

    @Override
    public Component getTextComponent() {
        return value().getDescription(asStack(1));
    }

    @Override
    public String getTranslationKey() {
        return value().getDescriptionId();
    }

    public final FluidRegistryObject<FLUID, BLOCK, BUCKET> textured(Identifier stillTexture) {
        return textured(stillTexture, stillTexture.withSuffix("_flow"));
    }

    public final FluidRegistryObject<FLUID, BLOCK, BUCKET> textured(Identifier stillTexture, Identifier flowingTexture) {
        this.stillTexture = stillTexture;
        this.flowingTexture = flowingTexture;
        return this;
    }

    public Identifier stillTexture() {
        return this.stillTexture;
    }

    public Identifier flowingTexture() {
        return this.flowingTexture;
    }

    public int color() {
        return this.tint;
    }
}