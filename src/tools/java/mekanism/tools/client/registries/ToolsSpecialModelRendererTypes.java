package mekanism.tools.client.registries;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import mekanism.tools.client.render.item.RenderMekanismShieldItem.UnbakedShield;
import mekanism.tools.common.MekanismTools;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;

public class ToolsSpecialModelRendererTypes {

    private ToolsSpecialModelRendererTypes() {
    }

    public static final DeferredMapCodecRegister<SpecialModelRenderer.Unbaked<?>> RENDERER_TYPES = new DeferredMapCodecRegister<>(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, MekanismTools.MODID);

    public static final DeferredMapCodecHolder<SpecialModelRenderer.Unbaked<?>, UnbakedShield> SHIELD = RENDERER_TYPES.registerCodec("shield", () -> RecordCodecBuilder.mapCodec(i -> i.group(
          Identifier.CODEC.fieldOf("texture").forGetter(UnbakedShield::texture)
    ).apply(i, UnbakedShield::new)));
}