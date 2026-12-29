package mekanism.api.security;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Locale;
import mekanism.api.IIncrementalEnum;
import mekanism.api.text.APILang;
import mekanism.api.text.EnumColor;
import mekanism.api.text.IHasTextComponent.IHasEnumNameTextComponent;
import mekanism.api.text.ILangEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Unmodifiable;

/// Simple security enum for defining different access levels.
///
/// @since 10.2.1
public enum SecurityMode implements IIncrementalEnum<SecurityMode>, IHasEnumNameTextComponent, StringRepresentable {
    /// Public Security: Everyone is allowed access.
    PUBLIC(APILang.PUBLIC, EnumColor.BRIGHT_GREEN),
    /// Private Security: Only the owner is allowed access.
    PRIVATE(APILang.PRIVATE, EnumColor.RED),
    /// Trusted Security: The owner and anyone they mark as trusted in their security desk are allowed access.
    TRUSTED(APILang.TRUSTED, EnumColor.INDIGO);

    /// Cached value of [SecurityMode#values()]
    ///
    /// @since 10.8.0
    @Unmodifiable
    public static final List<SecurityMode> VALUES = List.of(values());
    /// Codec for serializing security modes based on their name.
    ///
    /// @since 10.6.0
    public static final Codec<SecurityMode> CODEC = StringRepresentable.fromEnum(SecurityMode::values);
    /// Stream codec for syncing security modes by index.
    ///
    /// @since 10.6.0
    public static final EnumStreamCodec<SecurityMode> STREAM_CODEC = ByteBufCodecs.enumCodec(SecurityMode.class, SecurityMode::ordinal);

    private final String serializedName;
    private final ILangEntry langEntry;
    private final EnumColor color;

    SecurityMode(ILangEntry langEntry, EnumColor color) {
        this.serializedName = name().toLowerCase(Locale.ROOT);
        this.langEntry = langEntry;
        this.color = color;
    }

    @Override
    public Component getTextComponent() {
        return langEntry.translateColored(color);
    }

    @Override
    public int valueCount() {
        return VALUES.size();
    }

    @Override
    public SecurityMode byIndex(int index) {
        return STREAM_CODEC.byId(index);
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}