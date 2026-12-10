package mekanism.additions.common.item;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.Predicate;
import mekanism.additions.common.entity.EntityBalloon;
import mekanism.additions.common.registries.AdditionsDispenseBehaviors;
import mekanism.api.text.EnumColor;
import mekanism.api.text.TextComponentUtil;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ItemBalloon extends Item {

    private final EnumColor color;

    public ItemBalloon(Item.Properties properties, EnumColor color) {
        super(properties);
        this.color = color;
    }

    public EnumColor getColor() {
        return color;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide()) {
            boolean rightHand = MekanismUtils.isRightArm(player, hand);
            Vec3 shift = new Vec3(rightHand ? -0.4 : 0.4, 0, 0.3).yRot(-player.yBodyRot * Mth.DEG_TO_RAD);
            Vec3 pos = player.position().add(shift);
            EntityBalloon balloon = EntityBalloon.create(world, pos.x - 0.5, pos.y - 1.25, pos.z - 0.5, color);
            if (balloon == null) {
                return InteractionResult.FAIL;
            }
            world.addFreshEntity(balloon);
            world.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public Component getName(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ItemBalloon balloon) {
            return TextComponentUtil.build(balloon.getColor(), super.getName(stack));
        }
        return super.getName(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        if (player.isShiftKeyDown()) {
            BlockPos pos = context.getClickedPos();
            AABB bound = AABB.encapsulatingFullBlocks(pos, pos.above(2));
            List<EntityBalloon> balloonsNear = player.level().getEntitiesOfClass(EntityBalloon.class, bound);
            if (!balloonsNear.isEmpty()) {
                return InteractionResult.FAIL;
            }
            Level world = context.getLevel();
            if (WorldUtils.isValidReplaceableBlock(world, null, pos)) {
                pos = pos.below();
            }
            if (!Block.canSupportCenter(world, pos, Direction.UP)) {
                return InteractionResult.FAIL;
            }
            if (WorldUtils.isValidReplaceableBlock(world, null, pos.above()) && WorldUtils.isValidReplaceableBlock(world, null, pos.above(2))) {
                world.removeBlock(pos.above(), false);
                world.removeBlock(pos.above(2), false);
                if (!world.isClientSide()) {
                    EntityBalloon balloon = EntityBalloon.create(world, pos, color);
                    if (balloon == null) {
                        return InteractionResult.FAIL;
                    }
                    world.addFreshEntity(balloon);
                    stack.consume(1, player);
                    world.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            Level level = player.level();
            if (!level.isClientSide()) {
                AABB bound = new AABB(entity.getX() - 0.2, entity.getY() - 0.5, entity.getZ() - 0.2,
                      entity.getX() + 0.2, entity.getY() + entity.getBbHeight() + 4, entity.getZ() + 0.2);
                List<EntityBalloon> balloonsNear = level.getEntitiesOfClass(EntityBalloon.class, bound);
                for (EntityBalloon balloon : balloonsNear) {
                    if (balloon.isLatchedTo(entity)) {
                        return InteractionResult.SUCCESS;
                    }
                }
                EntityBalloon balloon = EntityBalloon.create(entity, color);
                if (balloon == null) {
                    return InteractionResult.FAIL;
                }
                level.addFreshEntity(balloon);
                stack.consume(1, player);
                level.gameEvent(player, GameEvent.ENTITY_PLACE, balloon.position());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public record BalloonDispenserBehavior(EnumColor color) implements DispenseBehavior {

        private static final Predicate<LivingEntity> HAS_NO_BALLOON = entity -> {
            if (entity.isSpectator()) {
                return false;
            }
            AABB bound = new AABB(entity.getX() - 0.2, entity.getY() - 0.5, entity.getZ() - 0.2,
                  entity.getX() + 0.2, entity.getY() + entity.getBbHeight() + 4, entity.getZ() + 0.2);
            for (EntityBalloon balloon : entity.level().getEntitiesOfClass(EntityBalloon.class, bound)) {
                if (balloon.isLatchedTo(entity)) {
                    return false;
                }
            }
            return true;
        };

        @Override
        public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack dispensed) {
            Direction side = source.state().getValue(DispenserBlock.FACING);
            BlockPos sourcePos = source.pos();
            ServerLevel level = source.level();
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(sourcePos.relative(side)), HAS_NO_BALLOON)) {
                EntityBalloon balloon = EntityBalloon.create(entity, color);
                if (balloon != null) {
                    level.addFreshEntity(balloon);
                    dispensed.shrink(1);
                    return DispenseBehavior.DispenseResult.success(dispensed);
                }
            }
            Vec3 pos = Vec3.atLowerCornerOf(sourcePos).add(0, -0.5, 0);
            switch (side) {
                case DOWN -> pos = pos.add(0, -3.5, 0);
                case NORTH -> pos = pos.add(0, -1, -0.5);
                case SOUTH -> pos = pos.add(0, -1, 0.5);
                case WEST -> pos = pos.add(-0.5, -1, 0);
                case EAST -> pos = pos.add(0.5, -1, 0);
            }
            EntityBalloon balloon = EntityBalloon.create(level, pos.x(), pos.y(), pos.z(), color);
            if (balloon != null) {
                level.addFreshEntity(balloon);
                level.gameEvent(null, GameEvent.ENTITY_PLACE, pos);
                dispensed.shrink(1);
                return DispenseBehavior.DispenseResult.success(dispensed);
            }
            return DispenseBehavior.DispenseResult.failure();
        }

        @Override
        public MapCodec<? extends DispenseBehavior> codec() {
            return AdditionsDispenseBehaviors.BALLOON.value();
        }
    }
}