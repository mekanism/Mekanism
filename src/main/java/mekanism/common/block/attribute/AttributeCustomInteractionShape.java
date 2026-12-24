package mekanism.common.block.attribute;

import com.mojang.datafixers.util.Either;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public record AttributeCustomInteractionShape(Either<VoxelShape, Map<Direction, VoxelShape>> bounds) implements CustomShapeAttribute {

    public static final AttributeCustomInteractionShape FULL_BLOCK = new AttributeCustomInteractionShape(Either.left(Shapes.block()));
}
