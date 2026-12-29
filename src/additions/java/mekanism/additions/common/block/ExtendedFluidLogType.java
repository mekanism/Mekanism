package mekanism.additions.common.block;

import mekanism.common.block.states.IFluidLogType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.material.Fluids;

public enum ExtendedFluidLogType implements IFluidLogType {
    EMPTY(FluidIds.EMPTY, Fluids.EMPTY),
    LAVA(FluidIds.LAVA, Fluids.LAVA);

    private final ResourceKey<Fluid> fluidKey;
    private final Fluid fluid;

    ExtendedFluidLogType(ResourceKey<Fluid> fluidKey, Fluid fluid) {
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