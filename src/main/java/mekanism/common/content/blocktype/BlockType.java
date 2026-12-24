package mekanism.common.content.blocktype;

import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import mekanism.api.text.IHasTranslationKey;
import mekanism.api.tier.ITier;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeCustomInteractionShape;
import mekanism.common.block.attribute.AttributeCustomShape;
import mekanism.common.block.attribute.AttributeHasBounding;
import mekanism.common.block.attribute.AttributeHasBounding.HandleBoundingBlock;
import mekanism.common.block.attribute.AttributeMultiblock;
import mekanism.common.block.attribute.AttributeSideConfig;
import mekanism.common.block.attribute.Attributes.AttributeComputerIntegration;
import mekanism.common.block.attribute.Attributes.AttributeCustomPathType;
import mekanism.common.block.attribute.Attributes.AttributeLight;
import mekanism.common.block.attribute.Attributes.AttributeMobSpawn;
import mekanism.common.block.interfaces.ITypeBlock;
import mekanism.common.lib.transmitter.TransmissionType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class BlockType {

    private final IHasTranslationKey description;

    private final Map<Class<? extends Attribute>, Attribute> attributeMap = new HashMap<>();

    public BlockType(IHasTranslationKey description) {
        this.description = description;
    }

    public boolean has(Class<? extends Attribute> type) {
        return attributeMap.containsKey(type);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <ATTRIBUTE extends Attribute> ATTRIBUTE get(Class<ATTRIBUTE> type) {
        return (ATTRIBUTE) attributeMap.get(type);
    }

    public <ATTRIBUTE extends Attribute> ATTRIBUTE getOrThrow(Class<ATTRIBUTE> type) {
        ATTRIBUTE attribute = get(type);
        if (attribute == null) {
            throw new IllegalStateException("Expected " + description + " to have an attribute of type " + type.getSimpleName());
        }
        return attribute;
    }

    @SafeVarargs
    protected final void setFrom(BlockTypeTile<?> tile, Class<? extends Attribute>... types) {
        for (Class<? extends Attribute> type : types) {
            attributeMap.put(type, tile.getOrThrow(type));
        }
    }

    public void add(Attribute... attrs) {
        for (Attribute attr : attrs) {
            attributeMap.put(attr.getClass(), attr);
        }
    }

    @SafeVarargs
    public final void remove(Class<? extends Attribute>... attrs) {
        for (Class<? extends Attribute> attr : attrs) {
            attributeMap.remove(attr);
        }
    }

    public Collection<Attribute> getAll() {
        return attributeMap.values();
    }

    public String getDescription() {
        return description.getTranslationKey();
    }

    public static boolean is(Block block, BlockType... types) {
        if (block instanceof ITypeBlock typeBlock) {
            for (BlockType type : types) {
                if (typeBlock.getType() == type) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    public static BlockType get(Block block) {
        return block instanceof ITypeBlock typeBlock ? typeBlock.getType() : null;
    }

    public static class BlockTypeBuilder<BLOCK extends BlockType, T extends BlockTypeBuilder<BLOCK, T>> {

        protected final BLOCK holder;

        protected BlockTypeBuilder(BLOCK holder) {
            this.holder = holder;
        }

        public static BlockTypeBuilder<BlockType, ?> createBlock(IHasTranslationKey description) {
            return new BlockTypeBuilder<>(new BlockType(description));
        }

        @SuppressWarnings("unchecked")
        public T self() {
            return (T) this;
        }

        /// This is the same as [#with(Attribute...)] except exists to make it more clear that we are replacing/overriding an existing attribute we added.
        public final T replace(Attribute... attrs) {
            return with(attrs);
        }

        public final T with(Attribute... attrs) {
            holder.add(attrs);
            return self();
        }

        public final T withBounding(HandleBoundingBlock boundingPosHandlers) {
            return with(new AttributeHasBounding(boundingPosHandlers));
        }

        @SafeVarargs
        public final T without(Class<? extends Attribute>... attrs) {
            holder.remove(attrs);
            return self();
        }

        public final T withSideConfig(TransmissionType... types) {
            return with(AttributeSideConfig.create(types));
        }

        public T withCustomShape(VoxelShape shape) {
            return with(new AttributeCustomShape(Either.left(shape)));
        }

        public T withCustomShape(Map<Direction, VoxelShape> shape) {
            return with(new AttributeCustomShape(Either.right(shape)));
        }

        public T withCustomShape(VoxelShape shape, VoxelShape interactionShape) {
            return withCustomShape(shape).with(new AttributeCustomInteractionShape(Either.left(interactionShape)));
        }

        public T withCustomShape(Map<Direction, VoxelShape> shape, Map<Direction, VoxelShape> interactionShape) {
            return withCustomShape(shape).with(new AttributeCustomInteractionShape(Either.right(interactionShape)));
        }

        public T withCustomShape(Map<Direction, VoxelShape> shape, VoxelShape interactionShape) {
            return withCustomShape(shape).with(new AttributeCustomInteractionShape(Either.left(interactionShape)));
        }

        public T withFullBlockInteraction() {
            return with(AttributeCustomInteractionShape.FULL_BLOCK);
        }

        public T withLight(int light) {
            return with(new AttributeLight(light));
        }

        public T withComputerSupport(String name) {
            return with(new AttributeComputerIntegration(name));
        }

        public T withComputerSupport(ITier tier, String name) {
            return withComputerSupport(tier.getBaseTier().getLowerName() + name);
        }

        public final T externalMultiblock() {
            return with(AttributeMultiblock.EXTERNAL, AttributeMobSpawn.WHEN_NOT_FORMED, AttributeCustomPathType.WHEN_NOT_FORMED);
        }

        public final T internalMultiblock() {
            return with(AttributeMultiblock.INTERNAL, AttributeMobSpawn.WHEN_NOT_FORMED, AttributeCustomPathType.WHEN_NOT_FORMED);
        }

        public BLOCK build() {
            return holder;
        }
    }
}
