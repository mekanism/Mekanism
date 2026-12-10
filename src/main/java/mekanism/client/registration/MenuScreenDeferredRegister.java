package mekanism.client.registration;

import mekanism.client.gui.machine.GuiAdvancedElectricMachine;
import mekanism.client.gui.machine.GuiElectricMachine;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;
import mekanism.common.tile.prefab.TileEntityElectricMachine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MenuScreenDeferredRegister extends MekanismDeferredDependentRegister<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> {

    private int uniqueIndex;

    public MenuScreenDeferredRegister(String namespace) {
        super(ClientRegistries.MENU_SCREEN, namespace);
    }

    public <MENU extends AbstractContainerMenu, SCREEN extends Screen & MenuAccess<MENU>> MekanismDeferredHolder<MenuScreens.ScreenConstructor<?, ?>,
          MenuScreens.ScreenConstructor<MENU, SCREEN>> registerMulti(ContainerTypeRegistryObject<MENU> holder, MenuScreens.ScreenConstructor<MENU, SCREEN> constructor) {
        return register(holder, new UniqueScreenConstructor<>(constructor, uniqueIndex++));
    }

    public <MENU extends AbstractContainerMenu, SCREEN extends Screen & MenuAccess<MENU>> MekanismDeferredHolder<MenuScreens.ScreenConstructor<?, ?>,
          MenuScreens.ScreenConstructor<MENU, SCREEN>> register(ContainerTypeRegistryObject<MENU> holder, MenuScreens.ScreenConstructor<MENU, SCREEN> constructor) {
        return register(holder, () -> constructor);
    }

    @SuppressWarnings("RedundantTypeArguments")
    public <TILE extends TileEntityElectricMachine<?, ?>, MENU extends MekanismTileContainer<TILE>> MekanismDeferredHolder<MenuScreens.ScreenConstructor<?, ?>,
          MenuScreens.ScreenConstructor<MENU, GuiElectricMachine<TILE, MENU>>> registerElectric(ContainerTypeRegistryObject<MENU> holder) {
        return this.<MENU, GuiElectricMachine<TILE, MENU>>registerMulti(holder, GuiElectricMachine::new);
    }

    @SuppressWarnings("RedundantTypeArguments")
    public <TILE extends TileEntityAdvancedElectricMachine<?, ?>, MENU extends MekanismTileContainer<TILE>> MekanismDeferredHolder<MenuScreens.ScreenConstructor<?, ?>,
          MenuScreens.ScreenConstructor<MENU, GuiAdvancedElectricMachine<TILE, MENU>>> registerAdvancedElectric(ContainerTypeRegistryObject<MENU> holder) {
        return this.<MENU, GuiAdvancedElectricMachine<TILE, MENU>>registerMulti(holder, GuiAdvancedElectricMachine::new);
    }

    private record UniqueScreenConstructor<MENU extends AbstractContainerMenu, SCREEN extends Screen & MenuAccess<MENU>>(
          MenuScreens.ScreenConstructor<MENU, SCREEN> internal, int uniqueIndex) implements MenuScreens.ScreenConstructor<MENU, SCREEN> {

        @Override
        public void fromPacket(Component title, MenuType<MENU> type, Minecraft minecraft, int containerId) {
            internal.fromPacket(title, type, minecraft, containerId);
        }

        @Override
        public SCREEN create(MENU menu, Inventory inventory, Component component) {
            return internal.create(menu, inventory, component);
        }
    }
}