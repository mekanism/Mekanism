package mekanism.client.gui.element.button;

import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.Mekanism;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteraction;
import mekanism.common.tile.TileEntityChemicalTank.GasMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class GuiGasMode extends MekanismButton {

    private static final Identifier IDLE = Mekanism.rl("chemical_mode/idle");
    private static final Identifier EXCESS = Mekanism.rl("chemical_mode/dump_excess");
    private static final Identifier DUMP = Mekanism.rl("chemical_mode/dump");

    private final TextAlignment textSide;
    private final Supplier<GasMode> gasModeSupplier;

    public GuiGasMode(IGuiWrapper gui, int x, int y, boolean left, Supplier<GasMode> gasModeSupplier, BlockPos pos, int tank) {
        super(builder(gui, gasModeSupplier.get().getTextComponent(), _ -> PacketUtils.sendToServer(new PacketGuiInteract(GuiInteraction.GAS_MODE_BUTTON, pos, tank)))
              .squareBounds(x, y, 10)
              .icon(() -> switch (gasModeSupplier.get()) {
                  case DUMPING_EXCESS -> EXCESS;
                  case DUMPING -> DUMP;
                  default -> IDLE;
              }));
        this.textSide = left ? TextAlignment.RIGHT : TextAlignment.LEFT;
        this.gasModeSupplier = gasModeSupplier;
    }

    @Override
    public Component getMessage() {
        return gasModeSupplier.get().getTextComponent();
    }

    @Override
    protected void extractText(GuiGraphicsExtractor graphics, Component text) {
        //Draw the text next to the button
        drawScrollingString(graphics, text, textSide == TextAlignment.RIGHT ? getX() - 69 : getRight(), getY() + 1, textSide, titleTextColor(), 69, 2, false);
    }
}