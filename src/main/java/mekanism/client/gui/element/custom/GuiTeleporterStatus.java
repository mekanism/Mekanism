package mekanism.client.gui.element.custom;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.MekanismWidget;
import mekanism.common.Mekanism;
import mekanism.common.tile.TileEntityTeleporter.TeleporterStatus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.resources.Identifier;

public class GuiTeleporterStatus extends MekanismWidget {

    private static final Identifier NEEDS_ENERGY = Mekanism.rl("teleporter/needs_energy");
    private static final Identifier NO_FRAME = Mekanism.rl("teleporter/no_frame");
    private static final Identifier NO_FREQUENCY = Mekanism.rl("teleporter/no_frequency");
    private static final Identifier NO_DESTINATION = Mekanism.rl("teleporter/no_link");
    private static final Identifier READY = Mekanism.rl("teleporter/ready");
    private static final Map<TeleporterStatus, Tooltip> CACHED_TOOLTIPS = new EnumMap<>(TeleporterStatus.class);

    private final BooleanSupplier hasFrequency;
    private final Supplier<TeleporterStatus> statusSupplier;

    public GuiTeleporterStatus(IGuiWrapper gui, BooleanSupplier hasFrequency, Supplier<TeleporterStatus> statusSupplier) {
        super(gui, 6, 6, 18, 18);
        this.hasFrequency = hasFrequency;
        this.statusSupplier = statusSupplier;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //Don't allow hovering or focussing the button to outline it
        graphics.blitSprite(GuiPipeline.TEXTURED, Mekanism.rl("button"), getX(), getY(), getWidth(), getHeight());
        Identifier overlay;
        if (hasFrequency.getAsBoolean()) {
            overlay = switch (statusSupplier.get()) {
                case READY -> READY;
                case NO_FRAME -> NO_FRAME;
                case NOT_ENOUGH_ENERGY -> NEEDS_ENERGY;
                default -> NO_DESTINATION;
            };
        } else {
            overlay = NO_FREQUENCY;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, overlay, getX(), getY(), getWidth(), getHeight());
    }

    @Override
    protected void updateTooltip() {
        TeleporterStatus status = hasFrequency.getAsBoolean() ? statusSupplier.get() : TeleporterStatus.NO_FREQUENCY;
        Tooltip statusDisplay = CACHED_TOOLTIPS.computeIfAbsent(status, s -> Tooltip.create(s.getTextComponent()));
        setTooltip(statusDisplay);
    }
}