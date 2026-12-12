package mekanism.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.render.IFancyFontRenderer;
import mekanism.common.Mekanism;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.util.text.EnergyDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public interface IGuiWrapper extends ContainerEventHandler, IFancyFontRenderer {

    default ItemStack getCarriedItem() {
        return ItemStack.EMPTY;
    }

    default Level getLevel() {
        return Minecraft.getInstance().level;
    }

    default RegistryAccess registryAccess() {
        return getLevel().registryAccess();
    }

    int getLeftPos();

    int getTopPos();

    @Override
    int getImageWidth();

    int getImageHeight();

    default void addWindow(GuiWindow window) {
        Mekanism.logger.error("Tried to call 'addWindow' but unsupported in {}", getClass().getName());
    }

    default void removeWindow(GuiWindow window) {
        Mekanism.logger.error("Tried to call 'removeWindow' but unsupported in {}", getClass().getName());
    }

    default boolean hasWindow(GuiWindow window) {
        Mekanism.logger.error("Tried to call 'hasWindow' but unsupported in {}", getClass().getName());
        return false;
    }

    default void checkWindowFocus(GuiWindow windowClicked, boolean isLeftMouse) {
        Mekanism.logger.error("Tried to call 'checkWindowFocus' but unsupported in {}", getClass().getName());
    }

    default boolean overNoButtons(@Nullable GuiWindow window, double mouseX, double mouseY) {
        List<? extends GuiEventListener> children;
        if (window == null) {
            children = children();
        } else {
            children = window.children();
        }
        return GuiUtils.findChild(children, mouseX, mouseY, (child, x, y) -> !(child instanceof SlotGroup) && child.isMouseOver(x, y)) == null;
    }

    default boolean currentlyQuickCrafting() {
        return false;
    }

    @Nullable
    default GuiWindow getWindowHovering(double mouseX, double mouseY) {
        return null;
    }

    default BooleanSupplier trackWarning(WarningType type, BooleanSupplier warningSupplier) {
        Mekanism.logger.error("Tried to call 'trackWarning' but unsupported in {}", getClass().getName());
        return warningSupplier;
    }

    default EnergyDisplay energyDisplayOf(EnergyHandler energyHandler) {
        return energyDisplayOf(energyHandler.getAmountAsLong(), energyHandler.getCapacityAsLong());
    }

    default EnergyDisplay energyDisplayOf(long energy) {
        return energyDisplayOf(energy, 0);
    }

    default EnergyDisplay energyDisplayOf(long energy, long max) {
        return EnergyDisplay.of(energy, max, Minecraft.getInstance().hasShiftDown());
    }

    //TODO - 26.3: Make this render via a PiP so that it supports scaling to sizes greater than one? Maybe we can hijack OversizedItemRenderState?
    default void renderItem(GuiGraphicsExtractor guiGraphics, ItemStack stack, int x, int y, float scale) {
        if (!stack.isEmpty()) {
            Matrix3x2fStack pose = guiGraphics.pose();
            pose.pushMatrix();
            pose.translate(x, y);
            pose.scale(scale, scale);
            guiGraphics.item(stack, 0, 0);
            pose.popMatrix();
        }
    }

    default void renderItemTooltipWithExtra(GuiGraphicsExtractor guiGraphics, ItemStack stack, int xAxis, int yAxis, List<Component> toAppend) {
        if (toAppend.isEmpty()) {
            guiGraphics.setTooltipForNextFrame(font(), stack, xAxis, yAxis);
        } else {
            List<Component> tooltip = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
            tooltip.addAll(toAppend);
            guiGraphics.setTooltipForNextFrame(font(), tooltip, stack.getTooltipImage(), stack, xAxis, yAxis);
        }
    }

    default void setSelectedWindow(SelectedWindowData selectedWindow) {
        Mekanism.logger.error("Tried to call 'setSelectedWindow' but unsupported in {}", getClass().getName());
    }
}