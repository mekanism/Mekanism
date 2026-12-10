package mekanism.common.block.states;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

public class BlockStateHelper {

    private BlockStateHelper() {
    }

    //Cardboard Box storage
    public static final BooleanProperty storageProperty = BooleanProperty.create("storage");
    //Fluid logged.
    public static final EnumProperty<FluidLogType> FLUID_LOGGED = EnumProperty.create("fluid_logged", FluidLogType.class);

    public static final BlockBehaviour.StatePredicate NEVER_PREDICATE = (_, _, _) -> false;
    public static final BlockBehaviour.StateArgumentPredicate<AABB> NEVER_VIEW_BLOCKING = (_, _, _, _) -> false;

    public static BlockState getDefaultState(BlockState state) {
        for (Attribute attr : Attribute.getAll(state.typeHolder())) {
            if (attr instanceof AttributeState atr) {
                state = atr.getDefaultState(state);
            }
        }
        Block block = state.getBlock();
        if (block instanceof IStateFluidLoggable fluidLoggable) {
            //Default the blocks to not being waterlogged, they have code to force waterlogging to true if being placed in water
            state = fluidLoggable.setState(state, Fluids.EMPTY);
        } else if (block instanceof SimpleWaterloggedBlock) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        if (block instanceof IStateStorage) {
            state = state.setValue(storageProperty, false);
        }
        return state;
    }

    public static void fillBlockStateContainer(Block block, StateDefinition.Builder<Block, BlockState> builder) {
        List<Property<?>> properties = new ArrayList<>();
        for (Attribute attr : Attribute.getAll(block.builtInRegistryHolder())) {
            if (attr instanceof AttributeState atr) {
                atr.fillBlockStateContainer(block, properties);
            }
        }
        if (block instanceof IStateStorage) {
            properties.add(storageProperty);
        }
        if (block instanceof IStateFluidLoggable fluidLoggable) {
            properties.add(fluidLoggable.getFluidLoggedProperty());
        } else if (block instanceof SimpleWaterloggedBlock) {
            properties.add(BlockStateProperties.WATERLOGGED);
        }
        if (!properties.isEmpty()) {
            builder.add(properties.toArray(new Property[0]));
        }
    }

    /// Helper to "hack" in and modify the light value precalculator for states to be able to use as a base level the value already set, but also modify it based on which
    /// fluid a block may be fluid logged with and then use that light level instead if it is higher.
    public static BlockBehaviour.Properties applyLightLevelAdjustments(BlockBehaviour.Properties properties) {
        return applyLightLevelAdjustments(properties, state -> state.getBlock() instanceof IStateFluidLoggable fluidLoggable ? fluidLoggable.getFluidLightLevel(state) : 0);
    }

    /// Helper to "hack" in and modify the light value precalculator for states to be able to use as a base level the value already set, but also modify it based on
    /// another function to allow for compounding the light values and then using that light level instead if it is higher.
    public static BlockBehaviour.Properties applyLightLevelAdjustments(BlockBehaviour.Properties properties, ToIntFunction<BlockState> toApply) {
        //Cache what the current light level function is
        ToIntFunction<BlockState> existingLightLevelFunction = properties.lightEmission;
        //And override the one in the properties in a way that we can modify if we have state information that should adjust it
        return properties.lightLevel(state -> Math.max(existingLightLevelFunction.applyAsInt(state), toApply.applyAsInt(state)));
    }

    @Nullable
    @Contract("null, _ -> null")
    public static BlockState getStateForPlacement(@Nullable BlockState state, BlockPlaceContext context) {
        return state == null ? null : getStateForPlacementNN(state, context);
    }

    public static BlockState getStateForPlacementNN(BlockState state, BlockPlaceContext context) {
        return getStateForPlacement(state, context.getLevel(), context.getClickedPos(), context.getPlayer(), context.getClickedFace());
    }

    public static BlockState getStateForPlacement(BlockState state, LevelAccessor world, BlockPos pos, @Nullable Player player, Direction face) {
        for (Attribute attr : Attribute.getAll(state.typeHolder())) {
            if (attr instanceof AttributeState atr) {
                state = atr.getStateForPlacement(state, world, pos, player, face);
            }
        }
        if (state.getBlock() instanceof IStateFluidLoggable fluidLoggable) {
            FluidState fluidState = world.getFluidState(pos);
            state = fluidLoggable.setState(state, fluidState.getType());
        } else if (state.getBlock() instanceof SimpleWaterloggedBlock) {
            if (world.getFluidState(pos).is(FluidIds.WATER)) {
                state = state.setValue(BlockStateProperties.WATERLOGGED, true);
            }
        }
        return state;
    }

    public static BlockState copyStateData(BlockState oldState, @Nullable Holder<Block> newBlockProvider) {
        if (newBlockProvider == null) {
            return oldState;
        }
        return copyStateData(oldState, newBlockProvider.value().defaultBlockState());
    }

    public static BlockState copyStateData(BlockState oldState, BlockState newState) {
        Block oldBlock = oldState.getBlock();
        Block newBlock = newState.getBlock();
        for (Attribute attr : Attribute.getAll(oldState.typeHolder())) {
            if (attr instanceof AttributeState atr) {
                newState = atr.copyStateData(oldState, newState);
            }
        }
        if (oldBlock instanceof IStateStorage && newBlock instanceof IStateStorage) {
            newState = newState.setValue(storageProperty, oldState.getValue(storageProperty));
        }
        if (newBlock instanceof IStateFluidLoggable newFluidLoggable) {
            FluidState oldFluidState = oldState.getFluidState();
            if (!oldFluidState.isEmpty()) {
                //Try to set the new state to the same as the old one had if the old one was not empty
                newState = newFluidLoggable.setState(newState, oldFluidState.getType());
            }
        } else if (newBlock instanceof SimpleWaterloggedBlock && oldState.getFluidState().is(FluidIds.WATER)) {
            newState = newState.setValue(BlockStateProperties.WATERLOGGED, true);
        }
        return newState;
    }
}