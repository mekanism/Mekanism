package mekanism.common.block.states;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.material.Fluids;

public enum FluidLogType implements IFluidLogType {
    EMPTY(FluidIds.EMPTY, Fluids.EMPTY),
    WATER(FluidIds.WATER, Fluids.WATER),
    LAVA(FluidIds.LAVA, Fluids.LAVA);

    private final ResourceKey<Fluid> fluidKey;
    private final Fluid fluid;

    FluidLogType(ResourceKey<Fluid> fluidKey, Fluid fluid) {
        this.fluidKey = fluidKey;
        this.fluid = fluid;
    }

    @Override
    public Fluid getFluid() {
        return fluid;
    }

    @Override
    public ResourceKey<Fluid> fluidKey() {
        return fluidKey;
    }
}