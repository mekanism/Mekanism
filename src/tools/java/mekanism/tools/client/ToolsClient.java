package mekanism.tools.client;

import mekanism.client.MekanismModDisplayInfo;
import mekanism.tools.client.registries.ToolsSpecialModelRendererTypes;
import mekanism.tools.client.render.GlowArmor;
import mekanism.tools.common.MekanismTools;
import mekanism.tools.common.ToolsLang;
import mekanism.tools.common.registries.ToolsItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo;

@Mod(value = MekanismTools.MODID, dist = Dist.CLIENT)
public class ToolsClient {

    public ToolsClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        container.<ModDisplayInfo>registerExtensionPoint(ModDisplayInfo.class, () -> new MekanismModDisplayInfo(container, ToolsLang.MEKANISM_TOOLS));
        ToolsSpecialModelRendererTypes.RENDERER_TYPES.register(modEventBus);
        modEventBus.addListener(RegisterClientExtensionsEvent.class, this::registerClientExtensions);
    }

    @SuppressWarnings("unchecked")
    private void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public Model<?> getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
                return original instanceof HumanoidModel<?> humanoidModel ? new GlowArmor<>(humanoidModel) : original;
            }
        }, ToolsItems.REFINED_GLOWSTONE_ARMOR.asListHumanoid().toArray(new Holder[0]));
    }
}