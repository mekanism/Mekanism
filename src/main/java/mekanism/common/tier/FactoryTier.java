package mekanism.common.tier;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Locale;
import mekanism.api.tier.BaseTier;
import mekanism.api.tier.ITier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Unmodifiable;

public enum FactoryTier implements ITier {
    BASIC(BaseTier.BASIC, 3),
    ADVANCED(BaseTier.ADVANCED, 5),
    ELITE(BaseTier.ELITE, 7),
    ULTIMATE(BaseTier.ULTIMATE, 9);

    /// Cached value of [FactoryTier#values()].
    @Unmodifiable
    public static final List<FactoryTier> VALUES = List.of(values());
    public static final EnumStreamCodec<FactoryTier> STREAM_CODEC = ByteBufCodecs.enumCodec(FactoryTier.class, FactoryTier::ordinal);
    public static final Codec<FactoryTier> CODEC = StringRepresentable.fromEnum(FactoryTier::values);

    private final String serializedName;
    public final int processes;
    private final BaseTier baseTier;

    FactoryTier(BaseTier tier, int process) {
        this.serializedName = name().toLowerCase(Locale.ROOT);
        processes = process;
        baseTier = tier;
    }

    @Override
    public BaseTier getBaseTier() {
        return baseTier;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }
}