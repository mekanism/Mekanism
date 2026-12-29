package mekanism.common.block.states;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;

public interface IFluidLogType extends StringRepresentable {

    default boolean isEmpty() {
        return fluidKey() == FluidIds.EMPTY;
    }

    Fluid getFluid();

    ResourceKey<Fluid> fluidKey();

    @Override
    default String getSerializedName() {
        return fluidKey().identifier().getPath();
    }
}