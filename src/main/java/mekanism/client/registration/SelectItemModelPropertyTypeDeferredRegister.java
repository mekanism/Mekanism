package mekanism.client.registration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.MekanismDeferredRegister;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;

public class SelectItemModelPropertyTypeDeferredRegister extends MekanismDeferredRegister<SelectItemModelProperty.Type<?, ?>> {

    public SelectItemModelPropertyTypeDeferredRegister(String namespace) {
        super(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, namespace);
    }

    public <TYPE, PROPERTY extends SelectItemModelProperty<TYPE>> MekanismDeferredHolder<SelectItemModelProperty.Type<?, ?>, SelectItemModelProperty.Type<PROPERTY, TYPE>> register(String name,
          Supplier<? extends Codec<TYPE>> valueCodec, Supplier<? extends MapCodec<PROPERTY>> propertyMapCodec) {
        return register(name, () -> SelectItemModelProperty.Type.create(propertyMapCodec.get(), valueCodec.get()));
    }
}