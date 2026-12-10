package mekanism.generators.client.registries;

import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import mekanism.generators.client.render.item.RenderWindGeneratorItem;
import mekanism.generators.common.MekanismGenerators;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

public class GeneratorsSpecialModelRendererTypes {

    private GeneratorsSpecialModelRendererTypes() {
    }

    public static final DeferredMapCodecRegister<SpecialModelRenderer.Unbaked<?>> RENDERER_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, MekanismGenerators.MODID);

    public static final DeferredMapCodecHolder<SpecialModelRenderer.Unbaked<?>, RenderWindGeneratorItem.Unbaked> WIND_GENERATOR = RENDERER_TYPES.registerUnitCodec("wind_generator_model", () -> RenderWindGeneratorItem.Unbaked.INSTANCE);
}