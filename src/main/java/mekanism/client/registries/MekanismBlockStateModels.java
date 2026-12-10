package mekanism.client.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.client.model.blockstate.EnergyCubeModel;
import mekanism.client.model.blockstate.HolidayBasedModelSelector;
import mekanism.client.model.blockstate.QIODriveArrayBlockStateModel;
import mekanism.client.model.blockstate.QIORedstoneAdapterModel;
import mekanism.client.model.blockstate.TransmitterBlockStateModel;
import mekanism.common.Mekanism;
import mekanism.common.base.holiday.Holiday;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;

public class MekanismBlockStateModels {

    private MekanismBlockStateModels() {
    }

    public static final DeferredMapCodecRegister<CustomUnbakedBlockStateModel> MODELS = new DeferredMapCodecRegister<>(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<CustomUnbakedBlockStateModel, EnergyCubeModel.Unbaked> ENERGY_CUBE = MODELS.registerCodec("energy_cube_sided", () -> RecordCodecBuilder.mapCodec(instance -> instance.group(
          Variant.MAP_CODEC.fieldOf("tier_model").forGetter(EnergyCubeModel.Unbaked::tierModel)
    ).apply(instance, EnergyCubeModel.Unbaked::new)));
    public static final DeferredMapCodecHolder<CustomUnbakedBlockStateModel, QIORedstoneAdapterModel.Unbaked> QIO_REDSTONE_ADAPTER = MODELS.registerCodec("special/qio_redstone_adapter", () -> RecordCodecBuilder.mapCodec(instance -> instance.group(
          Identifier.CODEC.fieldOf("unlit").forGetter(QIORedstoneAdapterModel.Unbaked::unlit),
          Identifier.CODEC.fieldOf("lit").forGetter(QIORedstoneAdapterModel.Unbaked::lit),
          Variant.SimpleModelState.MAP_CODEC.forGetter(QIORedstoneAdapterModel.Unbaked::state)
    ).apply(instance, QIORedstoneAdapterModel.Unbaked::new)));
    public static final DeferredMapCodecHolder<CustomUnbakedBlockStateModel, TransmitterBlockStateModel.Unbaked> TRANSMITTER = MODELS.registerCodec("special/transmitter", () -> RecordCodecBuilder.mapCodec(instance -> instance.group(
          Variant.MAP_CODEC.forGetter(TransmitterBlockStateModel.Unbaked::base),
          Identifier.CODEC.optionalFieldOf("glass").forGetter(TransmitterBlockStateModel.Unbaked::glass),
          Codec.BOOL.optionalFieldOf("hideContiguousJoin", true).forGetter(TransmitterBlockStateModel.Unbaked::hideContiguousJoin)
    ).apply(instance, TransmitterBlockStateModel.Unbaked::new)));
    public static final DeferredMapCodecHolder<CustomUnbakedBlockStateModel, QIODriveArrayBlockStateModel.Unbaked> QIO_DRIVE = MODELS.registerCodec("qio_drive", () -> Variant.MAP_CODEC
          .xmap(QIODriveArrayBlockStateModel.Unbaked::new, QIODriveArrayBlockStateModel.Unbaked::baseModel));
    public static final DeferredMapCodecHolder<CustomUnbakedBlockStateModel, HolidayBasedModelSelector> HOLIDAY_SELECTOR = MODELS.registerCodec("holiday_selector", () -> RecordCodecBuilder.mapCodec(instance -> instance.group(
          Variant.MAP_CODEC.forGetter(HolidayBasedModelSelector::defaultModel),
          Codec.unboundedMap(Holiday.CODEC, Identifier.CODEC).fieldOf("holidays").forGetter(HolidayBasedModelSelector::holidayVariants)
    ).apply(instance, HolidayBasedModelSelector::new)));
}