package mekanism.common.network;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.ByIdMap;

public enum MekClickType {
    LEFT,
    RIGHT,
    SHIFT_LEFT;

    public static final EnumStreamCodec<MekClickType> STREAM_CODEC = ByteBufCodecs.enumCodec(MekClickType.class, MekClickType::ordinal, ByIdMap.OutOfBoundsStrategy.WRAP);

    public static MekClickType left(boolean holdingShift) {
        return holdingShift ? SHIFT_LEFT : LEFT;
    }
}