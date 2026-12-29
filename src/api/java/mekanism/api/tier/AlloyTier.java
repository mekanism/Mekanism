package mekanism.api.tier;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.StringRepresentable;

/// Enum representing the different tiers of alloys.
public enum AlloyTier implements ITier, IAlloyTier {
    INFUSED("infused", BaseTier.ADVANCED),
    REINFORCED("reinforced", BaseTier.ELITE),
    ATOMIC("atomic", BaseTier.ULTIMATE);

    /// @since 10.8.0
    public static final EnumStreamCodec<AlloyTier> STREAM_CODEC = ByteBufCodecs.enumCodec(AlloyTier.class, AlloyTier::ordinal);
    /// @since 10.8.0
    public static final Codec<AlloyTier> CODEC = StringRepresentable.fromEnum(AlloyTier::values);

    private final BaseTier baseTier;
    private final String name;

    AlloyTier(String name, BaseTier base) {
        baseTier = base;
        this.name = name;
    }

    /// Gets the name of this alloy tier.
    ///
    /// @since 10.8.0, previously was `getName`
    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public BaseTier getBaseTier() {
        return baseTier;
    }

    @Override
    public int getBaseTierLevel() {
        return ITier.super.getBaseTierLevel();
    }
}