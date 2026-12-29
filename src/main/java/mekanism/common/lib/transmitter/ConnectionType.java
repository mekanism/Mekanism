package mekanism.common.lib.transmitter;

import java.util.List;
import java.util.Locale;
import mekanism.api.IIncrementalEnum;
import mekanism.api.text.EnumColor;
import mekanism.api.text.IHasTextComponent.IHasEnumNameTextComponent;
import mekanism.api.text.IHasTranslationKey;
import mekanism.api.text.ILangEntry;
import mekanism.common.MekanismLang;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Unmodifiable;

public enum ConnectionType implements IIncrementalEnum<ConnectionType>, StringRepresentable, IHasTranslationKey, IHasEnumNameTextComponent {
    NORMAL(MekanismLang.CONNECTION_NORMAL, EnumColor.ORANGE),
    PUSH(MekanismLang.CONNECTION_PUSH, EnumColor.BRIGHT_GREEN),
    PULL(MekanismLang.CONNECTION_PULL, EnumColor.YELLOW),
    NONE(MekanismLang.CONNECTION_NONE, EnumColor.WHITE);

    /// Cached value of [ConnectionType#values()]
    @Unmodifiable
    public static final List<ConnectionType> VALUES = List.of(values());
    public static final EnumStreamCodec<ConnectionType> STREAM_CODEC = ByteBufCodecs.enumCodec(ConnectionType.class, ConnectionType::ordinal);

    private final ILangEntry langEntry;
    private final EnumColor color;

    ConnectionType(ILangEntry langEntry, EnumColor color) {
        this.langEntry = langEntry;
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public Component getTextComponent() {
        return langEntry.translateColored(color);
    }

    @Override
    public String getTranslationKey() {
        return langEntry.getTranslationKey();
    }

    @Override
    public int valueCount() {
        return VALUES.size();
    }

    @Override
    public ConnectionType byIndex(int index) {
        return STREAM_CODEC.byId(index);
    }

    /// @return `true` If this connection type allows other things to insert into it.
    public boolean canAccept() {
        return this == NORMAL || this == PULL;
    }

    /// @return `true` If this connection type can send to other things or allow them to extract from it.
    public boolean canSendTo() {
        return this == NORMAL || this == PUSH;
    }
}