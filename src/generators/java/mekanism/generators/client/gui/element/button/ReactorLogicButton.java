package mekanism.generators.client.gui.element.button;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import mekanism.api.text.EnumColor;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.scroll.GuiInstallableScrollList;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.generators.common.base.IReactorLogic;
import mekanism.generators.common.base.IReactorLogicMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import org.jspecify.annotations.Nullable;

public class ReactorLogicButton<TYPE extends Enum<TYPE> & IReactorLogicMode<TYPE>> extends MekanismButton {

    private final IReactorLogic<TYPE> tile;
    private final Supplier<@Nullable TYPE> modeSupplier;

    public ReactorLogicButton(IGuiWrapper gui, int x, int y, int index, IReactorLogic<TYPE> tile, Class<TYPE> clazz, IntSupplier indexSupplier, Supplier<List<TYPE>> modeList,
          Consumer<TYPE> onPress) {
        Supplier<@Nullable TYPE> modeSupplier = () -> {
            int i = indexSupplier.getAsInt() + index;
            List<TYPE> modes = modeList.get();
            return i >= 0 && i < modes.size() ? modes.get(i) : null;
        };
        this.modeSupplier = modeSupplier;
        this.tile = tile;
        super(iconBuilder(gui, _ -> {
            TYPE mode = modeSupplier.get();
            if (mode != null) {
                onPress.accept(mode);
            }
        }).bounds(x, y, 128, 22)
              .tooltip(() -> {
                  TYPE mode = modeSupplier.get();
                  if (mode == null) {
                      return null;
                  }
                  return Tooltip.create(mode.getDescription());
              }));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        TYPE mode = modeSupplier.get();
        if (mode != null) {
            int color = mode.getColor().getPackedColor();
            graphics.blitSprite(GuiPipeline.TEXTURED, mode == tile.getMode() ? GuiInstallableScrollList.SELECTED : GuiInstallableScrollList.BASE,
                  getX(), getY(), getWidth(), getHeight(), color);
            graphics.blitSprite(GuiPipeline.TEXTURED, SlotType.NORMAL.getTexture(), getX() + 2, getY() + 2, SlotType.SLOT_SIZE, SlotType.SLOT_SIZE, color);
            graphics.item(mode.getRenderStack(), getX() + 3, getY() + 3);
            drawScrollingString(graphics, TextComponentUtil.build(EnumColor.WHITE, mode), getX() + 20, getY() + 2, TextAlignment.LEFT, titleTextColor(), width - 20, 2, false);
        }
    }
}