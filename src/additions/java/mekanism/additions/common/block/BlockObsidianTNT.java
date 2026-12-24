package mekanism.additions.common.block;

import com.mojang.serialization.MapCodec;
import mekanism.additions.common.entity.EntityObsidianTNT;
import mekanism.additions.common.registries.AdditionsDispenseBehaviors;
import mekanism.common.block.states.BlockStateHelper;
import mekanism.common.util.VoxelShapeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.SpawnTNTDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class BlockObsidianTNT extends TntBlock implements SimpleWaterloggedBlock {

    private static final VoxelShape BOUNDS = VoxelShapeUtils.combine(
          box(0, 0, 0, 16, 3, 16),//Wooden1
          box(0, 8, 0, 16, 11, 16),//Wooden2
          box(12.5, 11.8, 12.5, 13.5, 13.8, 13.5),//Wick1
          box(12.5, 11.5, 7.5, 13.5, 13.5, 8.5),//Wick2
          box(12.5, 11.8, 2.5, 13.5, 13.8, 3.5),//Wick3
          box(2.5, 11.8, 12.5, 3.5, 13.8, 13.5),//Wick4
          box(2.5, 11.5, 7.5, 3.5, 13.5, 8.5),//Wick5
          box(2.5, 11.8, 2.5, 3.5, 13.8, 3.5),//Wick6
          box(7.5, 11.5, 12.5, 8.5, 13.5, 13.5),//Wick7
          box(7.5, 11.5, 2.5, 8.5, 13.5, 3.5),//Wick8
          box(7.5, 11.8, 7.5, 8.5, 13.8, 8.5),//Wick9
          box(11, -1, 11, 15, 12, 15),//Rod1
          box(11, -1, 6, 15, 12, 10),//Rod2
          box(11, -1, 1, 15, 12, 5),//Rod3
          box(6, -1, 1, 10, 12, 5),//Rod4
          box(6, -1, 6, 10, 12, 10),//Rod5
          box(6, -1, 11, 10, 12, 15),//Rod6
          box(1, -1, 6, 5, 12, 10),//Rod7
          box(1, -1, 11, 5, 12, 15),//Rod8
          box(1, -1, 1, 5, 12, 5)//Rod9
    );
    private static final VoxelShape INTERACTION_SHAPE = column(16, -1, 13.8);

    public BlockObsidianTNT(BlockBehaviour.Properties properties) {
        super(BlockStateHelper.applyLightLevelAdjustments(properties.mapColor(MapColor.COLOR_BLACK).ignitedByLava()));
        //Uses getDefaultState as starting state to take into account the stuff from super
        registerDefaultState(BlockStateHelper.getDefaultState(defaultBlockState()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        BlockStateHelper.fillBlockStateContainer(this, builder);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return BlockStateHelper.getStateForPlacement(super.getStateForPlacement(context), context);
    }

    @Override
    public boolean onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction side, @Nullable LivingEntity source, ItemStack ignitionItem) {
        if (level instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
            if (source instanceof Player player && player.gameMode() == GameType.ADVENTURE
                && !ignitionItem.canBreakBlockInAdventureMode(new BlockInWorld(level, pos, false))) {
                return false;
            } else if (createAndAddEntity(level, pos, source)) {
                level.gameEvent(source, GameEvent.PRIME_FUSE, pos);
                return true;
            }
        }
        return false;
    }

    @Override
    public void wasExploded(ServerLevel level, BlockPos pos, Explosion explosion) {
        if (level.getGameRules().get(GameRules.TNT_EXPLODES)) {
            PrimedTnt tnt = new EntityObsidianTNT(level, pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F, explosion.getIndirectSourceEntity());
            tnt.setFuse(PrimedTnt.getRandomShortFuse(tnt.getFuse(), level.getRandom()));
            level.addFreshEntity(tnt);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BOUNDS;
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return INTERACTION_SHAPE;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos currentPos,
          Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            ticks.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, currentPos, facing, facingPos, facingState, random);
    }

    private static boolean createAndAddEntity(Level world, BlockPos pos, @Nullable LivingEntity igniter) {
        PrimedTnt tnt = new EntityObsidianTNT(world, pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F, igniter);
        if (world.addFreshEntity(tnt)) {
            world.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS);
            return true;
        }
        return false;
    }

    /// Based on [SpawnTNTDispenseBehavior]
    public static class SpawnObsidianTNTDispenseBehavior implements DispenseBehavior {

        public static final SpawnObsidianTNTDispenseBehavior INSTANCE = new SpawnObsidianTNTDispenseBehavior();

        private SpawnObsidianTNTDispenseBehavior() {
        }

        @Override
        public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack dispensed) {
            ServerLevel level = source.level();
            if (!level.getGameRules().get(GameRules.TNT_EXPLODES)) {
                return DispenseBehavior.DispenseResult.failure();
            }

            BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
            if (!createAndAddEntity(level, target, null)) {
                //Something went horribly wrong
                return DispenseResult.stoppingFailure();
            }
            level.gameEvent(null, GameEvent.ENTITY_PLACE, target);
            dispensed.shrink(1);
            return DispenseBehavior.DispenseResult.success(dispensed);
        }

        @Override
        public MapCodec<SpawnObsidianTNTDispenseBehavior> codec() {
            return AdditionsDispenseBehaviors.OBSIDIAN_TNT.value();
        }
    }

}