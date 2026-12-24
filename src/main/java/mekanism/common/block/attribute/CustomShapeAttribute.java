package mekanism.common.block.attribute;

import com.mojang.datafixers.util.Either;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface CustomShapeAttribute extends Attribute {

    Either<VoxelShape, Map<Direction, VoxelShape>> bounds();
}