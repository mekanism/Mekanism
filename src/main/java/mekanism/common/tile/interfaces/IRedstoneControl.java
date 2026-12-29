package mekanism.common.tile.interfaces;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Locale;
import mekanism.api.IIncrementalEnum;
import mekanism.api.text.IHasTextComponent.IHasEnumNameTextComponent;
import mekanism.api.text.ILangEntry;
import mekanism.common.MekanismLang;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Unmodifiable;

public interface IRedstoneControl {

    /// Gets the RedstoneControl type from this block.
    ///
    /// @return this block's RedstoneControl type
    RedstoneControl getControlType();

    /// Sets this block's RedstoneControl type to a new value.
    ///
    /// @param type RedstoneControl type to set
    void setControlType(RedstoneControl type);

    /// If the block is getting powered or not by redstone (indirectly).
    ///
    /// @return if the block is getting powered indirectly
    boolean isPowered();

    /// If the block was getting powered or not by redstone, last tick. Used for PULSE mode.
    boolean wasPowered();

    /// If the machine supports the given redstone control mode.
    boolean supportsMode(RedstoneControl mode);

    enum RedstoneControl implements IIncrementalEnum<RedstoneControl>, IHasEnumNameTextComponent, StringRepresentable {
        DISABLED(MekanismLang.REDSTONE_CONTROL_DISABLED),
        HIGH(MekanismLang.REDSTONE_CONTROL_HIGH),
        LOW(MekanismLang.REDSTONE_CONTROL_LOW),
        PULSE(MekanismLang.REDSTONE_CONTROL_PULSE);

        @Unmodifiable
        public static final List<RedstoneControl> VALUES = List.of(values());
        public static final Codec<RedstoneControl> CODEC = StringRepresentable.fromEnum(RedstoneControl::values);
        public static final EnumStreamCodec<RedstoneControl> STREAM_CODEC = ByteBufCodecs.enumCodec(RedstoneControl.class, RedstoneControl::ordinal);

        private final String serializedName;
        private final ILangEntry langEntry;

        RedstoneControl(ILangEntry langEntry) {
            this.serializedName = name().toLowerCase(Locale.ROOT);
            this.langEntry = langEntry;
        }

        @Override
        public Component getTextComponent() {
            return langEntry.translate();
        }

        @Override
        public int valueCount() {
            return VALUES.size();
        }

        @Override
        public RedstoneControl byIndex(int index) {
            return STREAM_CODEC.byId(index);
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}