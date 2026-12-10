package mekanism.client.registries;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.api.SerializationConstants;
import mekanism.client.model.item.ComponentItemModel;
import mekanism.client.model.item.QIODriveArrayItemModel;
import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class MekanismItemModelTypes {

    private MekanismItemModelTypes() {
    }

    public static final DeferredMapCodecRegister<ItemModel.Unbaked> MODEL_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.ITEM_MODEL_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<ItemModel.Unbaked, ComponentItemModel.Unbaked> COMPONENT_ITEM = MODEL_TYPES.registerCodec("component_item", () -> RecordCodecBuilder.mapCodec(i -> i.group(
              CuboidItemModelWrapper.Unbaked.MAP_CODEC.forGetter(ComponentItemModel.Unbaked::cuboidUnbaked),
              Identifier.CODEC.<ResourceKey<? extends Registry<?>>>xmap(ResourceKey::createRegistryKey, ResourceKey::identifier).fieldOf(SerializationConstants.MEK_DATA).forGetter(ComponentItemModel.Unbaked::componentRegistry)
        ).apply(i, ComponentItemModel.Unbaked::new)));
    public static final DeferredMapCodecHolder<ItemModel.Unbaked, QIODriveArrayItemModel.Unbaked> QIO_DRIVE_ITEM = MODEL_TYPES.registerCodec("qio_drive_item",
          () -> CuboidItemModelWrapper.Unbaked.MAP_CODEC.xmap(QIODriveArrayItemModel.Unbaked::new, QIODriveArrayItemModel.Unbaked::cuboidUnbaked));
}