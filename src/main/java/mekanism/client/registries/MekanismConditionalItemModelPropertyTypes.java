package mekanism.client.registries;

import mekanism.client.model.props.ConfigCardEncoded;
import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;

public class MekanismConditionalItemModelPropertyTypes {

    private MekanismConditionalItemModelPropertyTypes() {
    }

    public static final DeferredMapCodecRegister<ConditionalItemModelProperty> PROPERTY_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<ConditionalItemModelProperty, ConfigCardEncoded> CONFIG_CARD = PROPERTY_TYPES.registerUnitCodec("config_card", () -> ConfigCardEncoded.INSTANCE);
}