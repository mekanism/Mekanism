package mekanism.common.block.prefab;

import java.util.Map;
import java.util.Objects;
import mekanism.api.text.TextComponentUtil;
import mekanism.api.tier.BaseTier;
import mekanism.common.block.BlockMekanism;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeCustomInteractionShape;
import mekanism.common.block.attribute.AttributeCustomShape;
import mekanism.common.block.attribute.AttributeStateFacing;
import mekanism.common.block.attribute.Attributes.AttributeCustomPathType;
import mekanism.common.block.attribute.Attributes.AttributeCustomResistance;
import mekanism.common.block.attribute.CustomShapeAttribute;
import mekanism.common.block.interfaces.IColoredBlock;
import mekanism.common.block.interfaces.IHasDescription;
import mekanism.common.block.interfaces.ITypeBlock;
import mekanism.common.block.states.IStateFluidLoggable;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class BlockBase<TYPE extends BlockType> extends BlockMekanism implements IHasDescription, ITypeBlock {

    protected final TYPE type;

    public BlockBase(TYPE type, BlockBehaviour.Properties properties) {
        this.type = type;
        for (Attribute a : type.getAll()) {
            a.adjustProperties(properties);
        }
        super(properties);
    }

    @Override
    public final BlockType getType() {
        return type;
    }

    @Override
    public String getDescription() {
        return type.getDescription();
    }

    @Override
    public MutableComponent getName() {
        if (this instanceof IColoredBlock coloredBlock) {
            return TextComponentUtil.build(coloredBlock.getColor(), super.getName());
        }
        BaseTier baseTier = Attribute.getBaseTier(this);
        if (baseTier == null) {
            return super.getName();
        }
        return TextComponentUtil.build(baseTier.getTextColor(), super.getName());
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter world, BlockPos pos, Explosion explosion) {
        AttributeCustomResistance customResistance = type.get(AttributeCustomResistance.class);
        return customResistance == null ? super.getExplosionResistance(state, world, pos, explosion) : customResistance.resistance();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
        //If we have a custom shape which means we are not a full block then mark that movement is not
        // allowed through this block it is not a full block. Otherwise, use the normal handling for if movement is allowed
        return !type.has(AttributeCustomShape.class) && super.isPathfindable(state, pathType);
    }

    @Nullable
    @Override
    public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        AttributeCustomPathType customPathType = type.get(AttributeCustomPathType.class);
        if (customPathType != null) {
            PathType pathType = customPathType.pathCheck().getBlockPathType(state, level, pos, mob);
            if (pathType != null) {
                return pathType;
            }
        }
        return super.getBlockPathType(state, level, pos, mob);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        AttributeCustomShape customShape = type.get(AttributeCustomShape.class);
        if (customShape == null) {
            return super.getShape(state, level, pos, context);
        }
        return getShape(customShape, state);
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        AttributeCustomInteractionShape customShape = type.get(AttributeCustomInteractionShape.class);
        if (customShape == null) {
            return super.getInteractionShape(state, level, pos);
        }
        return getShape(customShape, state);
    }

    private VoxelShape getShape(CustomShapeAttribute customShape, BlockState state) {
        if (customShape.bounds().left().isPresent()) {
            //If there is only one voxel shape for this model use it directly regardless of the direction it is facing
            return customShape.bounds().left().get();
        }
        AttributeStateFacing attr = type.get(AttributeStateFacing.class);
        if (attr == null) {
            throw new IllegalStateException("AttributeStateFacing not found for a block with multiple custom shapes; " + this);
        }
        Map<Direction, VoxelShape> bounds = customShape.bounds().right().orElseThrow();
        return Objects.requireNonNull(bounds.get(attr.getDirection(state)));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player,
          InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown() && MekanismUtils.canUseAsWrench(stack)) {
            //Note: We don't handle checking if it is radioactive here, as the assumption is it doesn't have a tile so won't have that information
            if (!world.isClientSide()) {
                WorldUtils.dismantleBlock(state, world, pos, player, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    public static class BlockBaseModel<BLOCK extends BlockType> extends BlockBase<BLOCK> implements IStateFluidLoggable {

        public BlockBaseModel(BLOCK blockType, BlockBehaviour.Properties properties) {
            super(blockType, properties);
        }
    }
}