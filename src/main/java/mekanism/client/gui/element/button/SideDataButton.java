package mekanism.client.gui.element.button;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mekanism.api.RelativeSide;
import mekanism.api.text.EnumColor;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.MekanismLang;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.MekClickType;
import mekanism.common.network.PacketUtils;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class SideDataButton extends MekanismButton {

    private final ItemStack otherBlockItem;

    public SideDataButton(IGuiWrapper gui, int x, int y, RelativeSide slotPos, Supplier<@Nullable DataType> dataTypeSupplier, Supplier<@Nullable EnumColor> colorSupplier,
          TileEntityMekanism tile, SideDataPacketCreator packetCreator, boolean displayDataType) {
        Level tileWorld = tile.getLevel();
        ItemStack otherBlockItem;
        if (tileWorld != null) {
            Direction globalSide = slotPos.getDirection(tile.getDirection());
            BlockPos otherBlockPos = tile.getBlockPos().relative(globalSide);
            BlockState blockOnSide = tileWorld.getBlockState(otherBlockPos);
            if (!blockOnSide.isAir()) {
                otherBlockItem = blockOnSide.getCloneItemStack(otherBlockPos, tileWorld, false, gui.getPlayer());
            } else {
                otherBlockItem = ItemStack.EMPTY;
            }
        } else {
            otherBlockItem = ItemStack.EMPTY;
        }
        this.otherBlockItem = otherBlockItem;
        super(iconBuilder(gui, event -> PacketUtils.sendToServer(packetCreator.create(tile.getBlockPos(), MekClickType.left(event.hasShiftDown()), slotPos)))
              .onRightClick(_ -> PacketUtils.sendToServer(packetCreator.create(tile.getBlockPos(), MekClickType.RIGHT, slotPos)))
              .bounds(x, y, 22, 22)
              .blitBasicColor(() -> dataTypeSupplier.get() == null ? null : colorSupplier.get())
              .tooltip(() -> {
                  DataType dataType = dataTypeSupplier.get();
                  if (dataType == null) {
                      return null;
                  }
                  List<Component> tooltipLines = new ArrayList<>(3);
                  tooltipLines.add(TextComponentUtil.build(slotPos));
                  if (displayDataType) {
                      tooltipLines.add(TextComponentUtil.build(dataType.getColor(), dataType));
                  } else {
                      EnumColor color = colorSupplier.get();
                      tooltipLines.add(color == null ? MekanismLang.NONE.translate() : color.getColoredName());
                  }
                  if (!otherBlockItem.isEmpty()) {
                      tooltipLines.add(otherBlockItem.getHoverName());
                  }
                  return TooltipUtils.create(tooltipLines);
              }));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        if (!otherBlockItem.isEmpty()) {
            int itemX = getX() + 3;
            int itemY = getY() + 3;
            graphics.item(otherBlockItem, itemX, itemY);
            graphics.itemDecorations(font(), otherBlockItem, itemX, itemY);
        }
    }

    @FunctionalInterface
    public interface SideDataPacketCreator {

        IMekanismPacket create(BlockPos pos, MekClickType clickType, RelativeSide inputSide);
    }
}