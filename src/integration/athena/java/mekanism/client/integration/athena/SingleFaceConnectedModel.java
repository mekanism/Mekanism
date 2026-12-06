package mekanism.client.integration.athena;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import earth.terrarium.athena.api.client.models.AthenaModelAttributes;
import earth.terrarium.athena.api.client.models.AthenaModelType;
import earth.terrarium.athena.api.client.models.AthenaQuad;
import earth.terrarium.athena.api.client.models.AthenaSimpleModel;
import earth.terrarium.athena.api.client.utils.AppearanceAndTintGetter;
import earth.terrarium.athena.api.client.utils.CtmState;
import earth.terrarium.athena.api.client.utils.CtmState.BlockingMode;
import earth.terrarium.athena.api.client.utils.CtmUtils;
import earth.terrarium.athena.api.client.utils.ModelConnectionCondition;
import earth.terrarium.athena.impl.client.models.ctm.ConnectedTextureMap;
import earth.terrarium.athena.impl.client.models.ctm.CtmProvider;
import earth.terrarium.athena.impl.client.models.materials.MaterialStorage;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import mekanism.api.SerializationConstants;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SingleFaceConnectedModel extends AthenaSimpleModel {

    private static final MapCodec<SingleFaceConnectedModel> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
          Direction.CODEC.fieldOf(SerializationConstants.DIRECTION).forGetter(model -> model.direction),
          CtmProvider.Type.CODEC.fieldOf("ctm_texture").forGetter(model -> model.textureProvider),
          ModelConnectionCondition.CONNECTS_TO_CODEC.forGetter(model -> model.connectTo),
          AthenaModelAttributes.TINT_CODEC.forGetter(model -> model.attributes)
    ).apply(instance, SingleFaceConnectedModel::new));

    public static final AthenaModelType TYPE = new AthenaModelType(CODEC);

    private final MaterialStorage materials;
    private final ConnectedTextureMap textures;
    private final CtmProvider.Type textureProvider;
    private final ModelConnectionCondition connectTo;
    private final AthenaModelAttributes attributes;
    private final Direction direction;

    public SingleFaceConnectedModel(Direction direction, CtmProvider.Type textureProvider, ModelConnectionCondition connectTo, AthenaModelAttributes attributes) {
        this.direction = direction;
        this.textureProvider = textureProvider;
        this.connectTo = connectTo;
        this.attributes = attributes;

        this.materials = new MaterialStorage();
        this.textures = new ConnectedTextureMap(Map.of(direction, this.textureProvider.build(this.materials)));
    }

    @Override
    public AthenaModelType type() {
        return TYPE;
    }

    @Override
    public List<AthenaQuad> getQuads(AppearanceAndTintGetter level, BlockState state, BlockPos pos, Direction direction) {
        if (direction == this.direction) {
            return textures.getQuads(
                  direction,
                  CtmState.from(level, state, pos, direction, BlockingMode.IGNORE, CtmUtils.check(level, state, pos, direction, connectTo)),
                  0
            );
        }
        return Collections.emptyList();
    }

    @Override
    public Map<Direction, List<AthenaQuad>> getDefaultQuads(@Nullable Direction direction) {
        if (direction == this.direction) {
            return Collections.<Direction, List<AthenaQuad>>singletonMap(direction, textures.getQuads(direction, CtmState.ALL_FALSE, 0));
        }
        return Collections.emptyMap();
    }

    @Override
    public Int2ObjectMap<Baked> getTextures(Function<Material, Baked> getter) {
        return materials.resolve(getter);
    }

    @Override
    public AthenaModelAttributes getAttributes() {
        return attributes;
    }
}
