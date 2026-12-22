package mekanism.generators.client.gui.element.button;

import mekanism.api.text.EnumColor;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.common.network.PacketUtils;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract;
import mekanism.generators.common.network.to_server.PacketGeneratorsGuiInteract.GeneratorsGuiInteraction;
import mekanism.generators.common.tile.fission.TileEntityFissionReactorCasing;
import net.minecraft.client.gui.components.Tooltip;

public class FissionActivationButton extends MekanismButton {

    private static final Tooltip FORCE_DISABLED = Tooltip.create(GeneratorsLang.FISSION_FORCE_DISABLED.translate());

    private final TileEntityFissionReactorCasing tile;

    public FissionActivationButton(IGuiWrapper gui, int x, int y, int width, int height, TileEntityFissionReactorCasing tile) {
        this.tile = tile;
        super(builder(gui, GeneratorsLang.FISSION_ACTIVATE, _ -> PacketUtils.sendToServer(new PacketGeneratorsGuiInteract(GeneratorsGuiInteraction.FISSION_ACTIVE, tile, 1)))
              .bounds(x, y, width, height)
              .blitColor(EnumColor.DARK_GREEN)
              .tooltip(() -> tile.getMultiblock().isForceDisabled() ? FORCE_DISABLED : (Tooltip) null));
    }

    @Override
    protected boolean canDisplayTooltip() {
        return isHighlighted() && (isActive() || tile.getMultiblock().isForceDisabled());
    }
}