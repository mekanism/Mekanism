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

public interface IFluidContainerManager extends IHasMode {

    ContainerEditMode getContainerEditMode();

    enum ContainerEditMode implements IIncrementalEnum<ContainerEditMode>, IHasEnumNameTextComponent, StringRepresentable {
        BOTH(MekanismLang.FLUID_CONTAINER_BOTH),
        FILL(MekanismLang.FLUID_CONTAINER_FILL),
        EMPTY(MekanismLang.FLUID_CONTAINER_EMPTY);

        @Unmodifiable
        public static final List<ContainerEditMode> VALUES = List.of(values());
        public static final Codec<ContainerEditMode> CODEC = StringRepresentable.fromEnum(ContainerEditMode::values);
        public static final EnumStreamCodec<ContainerEditMode> STREAM_CODEC = ByteBufCodecs.enumCodec(ContainerEditMode.class, ContainerEditMode::ordinal);

        private final String serializedName;
        private final ILangEntry langEntry;

        ContainerEditMode(ILangEntry langEntry) {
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
        public ContainerEditMode byIndex(int index) {
            return STREAM_CODEC.byId(index);
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}