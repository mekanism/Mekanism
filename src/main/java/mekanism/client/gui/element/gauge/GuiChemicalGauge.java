package mekanism.client.gui.element.gauge;

import com.google.common.primitives.Ints;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.recipes.ingredients.chemical.display.ChemicalStackContentsFactory;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.PersistentWidget;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.network.to_server.PacketDropperUse.TankType;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jspecify.annotations.Nullable;

public class GuiChemicalGauge extends GuiTankGauge<ChemicalResource, IChemicalTank> {

    public static GuiChemicalGauge getDummy(GaugeType type, IGuiWrapper gui, int x, int y) {
        GuiChemicalGauge gauge = new GuiChemicalGauge(null, type, gui, x, y, type.getGaugeOverlay().getWidth() + 2, type.getGaugeOverlay().getHeight() + 2);
        gauge.dummy = true;
        return gauge;
    }

    @Nullable
    private GhostSlot<ChemicalStack> ghostRecipeData;

    private GuiChemicalGauge(@Nullable ITankInfoHandler<IChemicalTank> handler, GaugeType type, IGuiWrapper gui, int x, int y, int sizeX, int sizeY) {
        super(type, gui, x, y, sizeX, sizeY, handler, TankType.CHEMICAL_TANK, ChemicalResource.EMPTY);
    }

    public GuiChemicalGauge(Supplier<IChemicalTank> tankSupplier, Supplier<List<IChemicalTank>> tanksSupplier, GaugeType type, IGuiWrapper gui, int x, int y) {
        this(tankSupplier, tanksSupplier, type, gui, x, y, type.getGaugeOverlay().getWidth() + 2, type.getGaugeOverlay().getHeight() + 2);
    }

    public GuiChemicalGauge(Supplier<IChemicalTank> tankSupplier, Supplier<List<IChemicalTank>> tanksSupplier, GaugeType type, IGuiWrapper gui, int x, int y, int sizeX, int sizeY) {
        this(getInfoHandler(tankSupplier, tanksSupplier), type, gui, x, y, sizeX, sizeY);
    }

    @Override
    protected ChemicalResource getTypeOrDummy() {
        return ghostRecipeData == null ? super.getTypeOrDummy() : ChemicalResource.of(ghostRecipeData.getCurrent());
    }

    @Nullable
    @Override
    public TextureAtlasSprite getIcon() {
        ChemicalResource type = getTypeOrDummy();
        return type.isEmpty() ? null : MekanismRenderer.getChemicalTexture(type);
    }

    @Override
    public int getScaledLevel() {
        if (ghostRecipeData == null) {
            return super.getScaledLevel();
        }
        int maxMb = ghostRecipeData.extraData();
        double scale = maxMb == 0 ? 0 : ghostRecipeData.getCurrent().amount() / (double) maxMb;
        //Calculate a scaled level between 0.25 and 0.75 of the bar being filled
        return getScaledLevel(0.25 + scale / 2);
    }

    @Override
    protected Tooltip getContentsTooltip(ChemicalResource resource, long amount, TooltipContext context, @Nullable Player player, TooltipFlag tooltipFlag, @Nullable Component label) {
        ChemicalStack stack;
        if (ghostRecipeData != null) {
            stack = ghostRecipeData.getCurrent();
            resource = ChemicalResource.of(stack);
            amount = stack.amount();
        } else {
            stack = resource.toStack(Ints.saturatedCast(amount));
        }
        Component primaryLine = getPrimaryTooltipLine(resource, amount);
        List<Component> tooltip;
        if (stack.isEmpty()) {
            tooltip = new ArrayList<>();
            tooltip.add(primaryLine);
        } else {
            tooltip = new ArrayList<>(stack.getTooltipLines(context, player, tooltipFlag));
            tooltip.set(0, primaryLine);
        }
        if (label != null) {
            tooltip.addFirst(label);
        }
        return Tooltip.createForObject(tooltip, primaryLine, ItemStack.EMPTY, Optional.empty(), null, TooltipDisplay.DEFAULT);
    }

    @Override
    protected int getRenderColor() {
        return MekanismRenderer.color(getTypeOrDummy());
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        if (ghostRecipeData != null) {
            return Optional.of(ghostRecipeData.getCurrent());
        }
        IChemicalTank tank = getContainer();
        return tank == null || tank.isEmpty() ? Optional.empty() : Optional.of(tank.resource().toStack(tank.amountAsInt()));
    }

    @Override
    public TransmissionType getTransmission() {
        return TransmissionType.CHEMICAL;
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        super.syncFrom(oldWidget);
        ghostRecipeData = ((GuiChemicalGauge) oldWidget).ghostRecipeData;
    }

    @Override
    protected boolean isRenderingGhost() {
        return ghostRecipeData != null;
    }

    @Override
    public void setGhostData(SlotDisplay contents, Iterable<SlotDisplay> recipeContext, ContextMap context, SlotSelectTime slotSelectTime, boolean isResultSlot) {
        List<ChemicalStack> entries = contents.resolve(context, ChemicalStackContentsFactory.INSTANCE).toList();
        if (entries.isEmpty()) {
            ghostRecipeData = null;
        } else {
            ghostRecipeData = GhostSlot.createWithMaxTank(entries, recipeContext, context, slotSelectTime, isResultSlot);
        }
    }

    @Override
    public void clearGhostData() {
        ghostRecipeData = null;
    }
}