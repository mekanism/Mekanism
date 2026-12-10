package mekanism.client.registries;

import mekanism.client.model.itemtint.ColorComponent;
import mekanism.client.model.itemtint.ColorModulationTint;
import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;

public class MekanismItemTintSourceTypes {

    private MekanismItemTintSourceTypes() {
    }

    public static final DeferredMapCodecRegister<ItemTintSource> TINT_SOURCE_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<ItemTintSource, ColorComponent> COLOR_COMPONENT = TINT_SOURCE_TYPES.registerUnitCodec("color_component", () -> ColorComponent.INSTANCE);
    public static final DeferredMapCodecHolder<ItemTintSource, ColorModulationTint> COLOR_MODULATION_UNIT = TINT_SOURCE_TYPES.registerUnitCodec("color_modulation_unit", () -> ColorModulationTint.INSTANCE);
}