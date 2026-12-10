package mekanism.client.registries;

import mekanism.client.render.item.RenderRobitItem;
import mekanism.client.render.item.block.RenderEnergyCubeItem;
import mekanism.client.render.item.block.RenderFluidTankItem;
import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

public class MekanismSpecialModelRendererTypes {

    private MekanismSpecialModelRendererTypes() {
    }

    public static final DeferredMapCodecRegister<SpecialModelRenderer.Unbaked<?>> RENDERER_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<SpecialModelRenderer.Unbaked<?>, RenderFluidTankItem.Unbaked> FLUID_TANK = RENDERER_TYPES.registerUnitCodec("fluid_tank", () -> RenderFluidTankItem.Unbaked.INSTANCE);
    public static final DeferredMapCodecHolder<SpecialModelRenderer.Unbaked<?>, RenderEnergyCubeItem.Unbaked> ENERGY_CUBE = RENDERER_TYPES.registerUnitCodec("energy_cube", () -> RenderEnergyCubeItem.Unbaked.INSTANCE);
    public static final DeferredMapCodecHolder<SpecialModelRenderer.Unbaked<?>, RenderRobitItem.Unbaked> ROBIT = RENDERER_TYPES.registerUnitCodec("robit", () -> RenderRobitItem.Unbaked.INSTANCE);
}