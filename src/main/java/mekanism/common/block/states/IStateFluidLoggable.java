package mekanism.common.block.states;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public interface IStateFluidLoggable extends BucketPickup, LiquidBlockContainer {

    default boolean isValidFluid(FluidState state) {
        for (IFluidLogType possibleValue : getFluidLoggedProperty().getPossibleValues()) {
            if (state.is(possibleValue.fluidKey())) {
                return true;
            }
        }
        return false;
    }

    /// Gets the fluids this fluid loggable block supports. Overriding this is an easy way to change the block from supporting water and lava logging to supporting
    /// specific different types of fluid, but dynamic fluid stuff cannot be done without a sizeable patch to forge/a change in vanilla so that
    /// [BlockState#getFluidState()] has position information.
    ///
    /// @return BlockState property for representing fluid loggable blocks
    default EnumProperty<? extends IFluidLogType> getFluidLoggedProperty() {
        return BlockStateHelper.FLUID_LOGGED;
    }

    default FluidState getFluid(BlockState state) {
        Fluid fluid = state.getValue(getFluidLoggedProperty()).getFluid();
        if (fluid instanceof FlowingFluid) {//Note: We know this isn't empty
            return ((FlowingFluid) fluid).getSource();
        }
        return fluid.defaultFluidState();
    }

    default int getFluidLightLevel(BlockState state) {
        return getFluid(state).getType().getLightEmission();
    }

    default void updateFluids(LevelReader world, BlockPos currentPos, BlockState state, ScheduledTickAccess tickAccess) {
        IFluidLogType fluidLogged = state.getValue(getFluidLoggedProperty());
        if (!fluidLogged.isEmpty()) {
            Fluid fluid = fluidLogged.getFluid();
            tickAccess.scheduleTick(currentPos, fluid, fluid.getTickDelay(world));
        }
    }

    @Override
    default boolean canPlaceLiquid(@Nullable LivingEntity owner, BlockGetter world, BlockPos pos, BlockState state, FluidState fluidState) {
        return state.getValue(getFluidLoggedProperty()).isEmpty() && fluidState.isSource() && isValidFluid(fluidState);
    }

    default BlockState setEmptyState(BlockState state) {
        return setState(state, Fluids.EMPTY.defaultFluidState());
    }

    default BlockState setState(BlockState state, FluidState fluid) {
        return setState(state, fluid, getFluidLoggedProperty());
    }

    private static <T extends Enum<T> & StringRepresentable & IFluidLogType> BlockState setState(BlockState state, FluidState fluid, EnumProperty<T> property) {
        for (T possibleValue : property.getPossibleValues()) {
            if (fluid.is(possibleValue.fluidKey())) {
                return state.setValue(property, possibleValue);
            }
        }
        return state;
    }

    /// Overwritten to check against canContainFluid instead of inlining the check to water directly.
    @Override
    default boolean placeLiquid(LevelAccessor world, BlockPos pos, BlockState state, FluidState fluidState) {
        if (canPlaceLiquid(null, world, pos, state, fluidState)) {
            if (!world.isClientSide()) {
                Fluid fluid = fluidState.getType();
                world.setBlock(pos, setState(state, fluidState), Block.UPDATE_ALL);
                world.scheduleTick(pos, fluid, fluid.getTickDelay(world));
            }
            return true;
        }
        return false;
    }

    @Override
    default ItemStack pickupBlock(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
        IFluidLogType fluidLogged = state.getValue(getFluidLoggedProperty());
        if (!fluidLogged.isEmpty()) {
            ItemStack bucket = fluidLogged.getFluid().getBucket(level, pos, state.getFluidState());
            if (!bucket.isEmpty()) {
                level.setBlock(pos, setEmptyState(state), Block.UPDATE_ALL);
                return bucket;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    default Optional<SoundEvent> getPickupSound() {
        return Optional.empty();
    }

    @Override
    default Optional<SoundEvent> getPickupSound(BlockState state) {
        return getFluid(state).getType().getPickupSound();
    }
}