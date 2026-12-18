package mekanism.client.gui.element.gauge;

import java.util.Optional;
import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.PersistentWidget;
import mekanism.client.gui.recipe_book.IGhostRecipeComponent;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerIngredientHelper;
import mekanism.common.capabilities.merged.MergedTank;
import mekanism.common.lib.multiblock.IMultiblockContents;
import mekanism.common.lib.transmitter.TransmissionType;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jspecify.annotations.Nullable;

public class GuiMergedTankGauge extends GuiGauge<@Nullable Void> implements IRecipeViewerIngredientHelper, IGhostRecipeComponent {

    private final Supplier<MergedTank> mergedTankSupplier;
    private final Supplier<IMultiblockContents> handlerSupplier;

    private final GuiFluidGauge fluidGauge;
    private final GuiChemicalGauge chemicalGauge;

    public GuiMergedTankGauge(Supplier<MergedTank> mergedTankSupplier, Supplier<IMultiblockContents> handlerSupplier, GaugeType type, IGuiWrapper gui, int x, int y) {
        this(mergedTankSupplier, handlerSupplier, type, gui, x, y, type.getGaugeOverlay().getWidth() + 2, type.getGaugeOverlay().getHeight() + 2);
    }

    public GuiMergedTankGauge(Supplier<MergedTank> mergedTankSupplier, Supplier<IMultiblockContents> handlerSupplier, GaugeType type, IGuiWrapper gui, int x, int y, int width,
          int height) {
        super(type, gui, x, y, width, height);
        this.mergedTankSupplier = mergedTankSupplier;
        this.handlerSupplier = handlerSupplier;
        fluidGauge = new GuiFluidGauge(() -> this.mergedTankSupplier.get().getFluidTank(), () -> this.handlerSupplier.get().getFluidTanks(), type, gui, x, y, width, height);
        chemicalGauge = new GuiChemicalGauge(() -> this.mergedTankSupplier.get().getChemicalTank(), () -> this.handlerSupplier.get().getChemicalTanks(), type, gui, x, y, width, height);
    }

    public GuiMergedTankGauge setLabel(Component label) {
        fluidGauge.setLabel(label);
        chemicalGauge.setLabel(label);
        return this;
    }

    @Override
    public GaugeOverlay getGaugeOverlay() {
        return getCurrentGauge().getGaugeOverlay();
    }

    @Override
    protected GaugeInfo getGaugeColor() {
        return getCurrentGauge().getGaugeColor();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        GuiTankGauge<?, ?> currentGauge = getCurrentGaugeNoFallback();
        if (currentGauge == null) {
            //If all the tanks are currently empty, pass the click event to all of them;
            // if multiple types are somehow stored in the dropper, insertion checks should prevent them from being inserted at the same time
            return fluidGauge.mouseClicked(event, isDoubleClick) | chemicalGauge.mouseClicked(event, isDoubleClick);
        }
        //Otherwise, just send the click event to the corresponding gauge
        return currentGauge.mouseClicked(event, isDoubleClick);
    }

    @Override
    protected int getRenderColor() {
        GuiTankGauge<?, ?> currentGauge = getCurrentGaugeNoFallback();
        if (currentGauge != null) {
            return currentGauge.getRenderColor();
        }
        return super.getRenderColor();
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        GuiTankGauge<?, ?> currentGauge = getCurrentGaugeNoFallback();
        return currentGauge == null ? Optional.empty() : currentGauge.getIngredient(mouseX, mouseY);
    }

    @Override
    public Rect2i getIngredientBounds(double mouseX, double mouseY) {
        GuiTankGauge<?, ?> currentGauge = getCurrentGaugeNoFallback();
        return currentGauge == null ? new Rect2i(getX() + 1, getY() + 1, width - 2, height - 2) : currentGauge.getIngredientBounds(mouseX, mouseY);
    }

    @Override
    public int getScaledLevel() {
        GuiTankGauge<?, ?> currentGauge = getCurrentGaugeNoFallback();
        return currentGauge == null ? 0 : currentGauge.getScaledLevel();
    }

    @Nullable
    @Override
    public TextureAtlasSprite getIcon() {
        return getCurrentGauge().getIcon();
    }

    @Override
    public Tooltip getTooltipText() {
        return getCurrentGauge().getTooltipText();
    }

    @Nullable
    @Override
    public TransmissionType getTransmission() {
        return getCurrentGauge().getTransmission();
    }

    private GuiTankGauge<?, ?> getCurrentGauge() {
        GuiTankGauge<?, ?> currentGauge = getCurrentGaugeNoFallback();
        //Fallback to the fluid gauge
        return currentGauge == null ? fluidGauge : currentGauge;
    }

    @Nullable
    public GuiTankGauge<?, ?> getCurrentGaugeNoFallback() {
        if (fluidGauge.isRenderingGhost()) {
            return fluidGauge;
        } else if (chemicalGauge.isRenderingGhost()) {
            return chemicalGauge;
        }
        MergedTank mergedTank = mergedTankSupplier.get();
        return switch (mergedTank.getCurrentType()) {
            case FLUID -> fluidGauge;
            case CHEMICAL -> chemicalGauge;
            default -> null;
        };
    }

    @Override
    protected boolean isRenderingGhost() {
        return fluidGauge.isRenderingGhost() || chemicalGauge.isRenderingGhost();
    }

    @Override
    public boolean hasPersistentData() {
        return isRenderingGhost() || super.hasPersistentData();
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        super.syncFrom(oldWidget);
        GuiMergedTankGauge mergedGauge = (GuiMergedTankGauge) oldWidget;
        fluidGauge.syncFrom(mergedGauge.fluidGauge);
        chemicalGauge.syncFrom(mergedGauge.chemicalGauge);
    }

    @Override
    public void setGhostData(SlotDisplay contents, Iterable<SlotDisplay> recipeContext, ContextMap context, SlotSelectTime slotSelectTime, boolean isResultSlot) {
        fluidGauge.setGhostData(contents, recipeContext, context, slotSelectTime, isResultSlot);
        chemicalGauge.setGhostData(contents, recipeContext, context, slotSelectTime, isResultSlot);
    }

    @Override
    public void clearGhostData() {
        fluidGauge.clearGhostData();
        chemicalGauge.clearGhostData();
    }

    @Override
    public final void transferToNewGuiInternal(IGuiWrapper gui) {
        super.transferToNewGuiInternal(gui);
        fluidGauge.transferToNewGui(gui);
        chemicalGauge.transferToNewGui(gui);
    }

    @Override
    public void resize(int prevLeft, int prevTop, int left, int top) {
        super.resize(prevLeft, prevTop, left, top);
        fluidGauge.resize(prevLeft, prevTop, left, top);
        chemicalGauge.resize(prevLeft, prevTop, left, top);
    }

    @Override
    public void move(int changeX, int changeY) {
        super.move(changeX, changeY);
        fluidGauge.move(changeX, changeY);
        chemicalGauge.move(changeX, changeY);
    }
}