package mekanism.client.gui.element.button;

import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.tile.TileEntityChemicalTank.GasMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class GuiGasMode extends MekanismImageButton {

    private static final Identifier IDLE = Mekanism.rl("chemical_mode/idle");
    private static final Identifier EXCESS = Mekanism.rl("chemical_mode/dump_excess");
    private static final Identifier DUMP = Mekanism.rl("chemical_mode/dump");

    @Nullable
    private final Tooltip dumpExcess;
    @Nullable
    private final Tooltip dump;
    private final TextAlignment textSide;
    private final Supplier<GasMode> gasModeSupplier;

    public GuiGasMode(IGuiWrapper gui, int x, int y, boolean left, Supplier<GasMode> gasModeSupplier, BlockPos pos, int tank) {
        this(gui, x, y, left, gasModeSupplier, pos, tank, null, null);
    }

    public GuiGasMode(IGuiWrapper gui, int x, int y, boolean left, Supplier<GasMode> gasModeSupplier, BlockPos pos, int tank, @Nullable Tooltip dumpExcess, @Nullable Tooltip dump) {
        super(gui, x, y, 10, IDLE, (_, _, _) -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.GAS_MODE_BUTTON, pos, tank)));
        this.textSide = left ? TextAlignment.RIGHT : TextAlignment.LEFT;
        this.gasModeSupplier = gasModeSupplier;
        this.dumpExcess = dumpExcess;
        this.dump = dump;
    }

    @Override
    protected Identifier getResource() {
        return switch (gasModeSupplier.get()) {
            case DUMPING_EXCESS -> EXCESS;
            case DUMPING -> DUMP;
            default -> super.getResource();
        };
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        //Draw the text next to the button
        int start = textSide == TextAlignment.RIGHT ? getX() - 69 : getRight();
        drawScrollingString(graphics, gasModeSupplier.get().getTextComponent(), start, getY() + 1, textSide, titleTextColor(), 69, 2, false);
    }

    @Override
    protected void updateTooltip() {
        if (dumpExcess != null) {
            GasMode dumpMode = gasModeSupplier.get();
            if (dumpMode != GasMode.IDLE) {
                setTooltip(dumpMode == GasMode.DUMPING_EXCESS ? dumpExcess : dump);
            } else {
                clearTooltip();
            }
        }
    }
}