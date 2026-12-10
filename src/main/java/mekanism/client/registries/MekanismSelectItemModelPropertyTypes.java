package mekanism.client.registries;

import com.mojang.serialization.MapCodec;
import mekanism.client.model.props.ClientRadiationScale;
import mekanism.client.model.props.CraftingFormulaStatus;
import mekanism.client.model.props.CraftingFormulaStatus.CraftingCardStatus;
import mekanism.client.registration.SelectItemModelPropertyTypeDeferredRegister;
import mekanism.common.Mekanism;
import mekanism.common.lib.radiation.RadiationScale;
import mekanism.common.registration.MekanismDeferredHolder;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;

public class MekanismSelectItemModelPropertyTypes {

    private MekanismSelectItemModelPropertyTypes() {
    }

    public static final SelectItemModelPropertyTypeDeferredRegister PROPERTY_TYPES = new SelectItemModelPropertyTypeDeferredRegister(Mekanism.MODID);

    public static final MekanismDeferredHolder<SelectItemModelProperty.Type<?, ?>, SelectItemModelProperty.Type<CraftingFormulaStatus, CraftingCardStatus>> CRAFTING_FORMULA =
          PROPERTY_TYPES.register("crafting_formula", () -> CraftingCardStatus.CODEC, () -> MapCodec.unit(new CraftingFormulaStatus()));
    public static final MekanismDeferredHolder<SelectItemModelProperty.Type<?, ?>, SelectItemModelProperty.Type<ClientRadiationScale, RadiationScale>> RADIATION_SCALE =
          PROPERTY_TYPES.register("client_radiation", () -> RadiationScale.CODEC, () -> MapCodec.unit(ClientRadiationScale.INSTANCE));
}