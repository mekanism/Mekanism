package mekanism.common.integration.lookingat;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;

public enum LookingAtElementType {
    CHEMICAL(ChemicalElement.STREAM_CODEC),
    ENERGY(EnergyElement.STREAM_CODEC),
    FLUID(FluidElement.STREAM_CODEC),
    TEXT(TextElement.STREAM_CODEC);

    public static final EnumStreamCodec<LookingAtElementType> STREAM_CODEC = ByteBufCodecs.enumCodec(LookingAtElementType.class, LookingAtElementType::ordinal, ByIdMap.OutOfBoundsStrategy.WRAP);

    public static final StreamCodec<RegistryFriendlyByteBuf, ILookingAtElement> ELEMENT_STREAM_CODEC = STREAM_CODEC.<RegistryFriendlyByteBuf>cast().dispatch(
          LookingAtElementType::getType,
          type -> type.elementStreamCodec
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, List<ILookingAtElement>> ELEMENT_LIST_STREAM_CODEC = ELEMENT_STREAM_CODEC.apply(ByteBufCodecs.list());

    private final StreamCodec<? super RegistryFriendlyByteBuf, ? extends ILookingAtElement> elementStreamCodec;

    LookingAtElementType(StreamCodec<? super RegistryFriendlyByteBuf, ? extends ILookingAtElement> elementStreamCodec) {
        this.elementStreamCodec = elementStreamCodec;
    }

    private static LookingAtElementType getType(ILookingAtElement element) {
        return switch (element) {
            case ChemicalElement _ -> CHEMICAL;
            case EnergyElement _ -> ENERGY;
            case FluidElement _ -> FLUID;
            case TextElement _ -> TEXT;
        };
    }
}