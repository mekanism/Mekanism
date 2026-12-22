package mekanism.client.gui.element.button;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import mekanism.api.text.EnumColor;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.slot.GuiSequencedSlotDisplay;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.filter.FilterManager;
import mekanism.common.content.filter.IFilter;
import mekanism.common.content.filter.IItemStackFilter;
import mekanism.common.content.filter.IModIDFilter;
import mekanism.common.content.filter.ITagFilter;
import mekanism.common.content.oredictionificator.OredictionificatorFilter;
import mekanism.common.content.oredictionificator.OredictionificatorItemFilter;
import mekanism.common.content.qio.filter.QIOItemStackFilter;
import mekanism.common.content.transporter.SorterFilter;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public class FilterButton extends GuiElement {

    private static final WidgetSprites SPRITES = new WidgetSprites(Mekanism.rl("list/filter/base"), Mekanism.rl("list/filter/hovered"));

    protected final FilterManager<?> filterManager;
    private final ObjIntConsumer<@Nullable IFilter<?>> onPress;
    private final GuiSequencedSlotDisplay slotDisplay;
    private final IntSupplier filterIndex;
    private final RadioButton toggleButton;
    private final GuiSlot slot;
    private final int index;
    @Nullable
    private IFilter<?> prevFilter;

    @Nullable
    private static IFilter<?> getFilter(FilterManager<?> filterManager, int index) {
        if (index >= 0 && index < filterManager.count()) {
            return filterManager.getFilters().get(index);
        }
        return null;
    }

    public FilterButton(IGuiWrapper gui, int x, int y, int width, int height, int index, IntSupplier filterIndex, FilterManager<?> filterManager,
          ObjIntConsumer<@Nullable IFilter<?>> onPress, IntConsumer toggleButtonPress) {
        super(gui, x, y, width, height, CommonComponents.EMPTY);
        this.onPress = onPress;
        this.index = index;
        this.filterIndex = filterIndex;
        this.filterManager = filterManager;
        slot = addChild(new GuiSlot(SlotType.NORMAL, gui, getRelativeX() + 2, getRelativeY() + 2));
        slotDisplay = addChild(new GuiSequencedSlotDisplay(gui, getRelativeX() + 3, getRelativeY() + 3, () -> {
            IFilter<?> filter = getFilter();
            return filter == null ? SlotDisplay.Empty.INSTANCE : filter.asSlotDisplay(gui.registryAccess());
        }));
        toggleButton = addChild(new RadioButton(gui, getRelativeRight() - RadioButton.RADIO_SIZE - getToggleXShift(), getRelativeY() + (this.height / 2) - (RadioButton.RADIO_SIZE / 2),
              this::isEnabled, _ -> toggleButtonPress.accept(getActualIndex()),
              MekanismLang.FILTER_STATE.translate(EnumColor.BRIGHT_GREEN, MekanismLang.MODULE_ENABLED_LOWER), MekanismLang.FILTER_STATE.translate(EnumColor.RED, MekanismLang.MODULE_DISABLED_LOWER)));
    }

    private boolean isEnabled() {
        IFilter<?> filter = getFilter();
        return filter != null && filter.isEnabled();
    }

    protected int getToggleXShift() {
        return 4;
    }

    protected int getActualIndex() {
        return filterIndex.getAsInt() + index;
    }

    @Nullable
    protected IFilter<?> getFilter() {
        return getFilter(filterManager, getActualIndex());
    }

    public FilterButton warning(WarningType type, Predicate<@Nullable IFilter<?>> hasWarning) {
        //Proxy applying the warning to the slot
        slot.warning(type, () -> hasWarning.test(getFilter()));
        return this;
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        //TODO: Should we check visibility before passing things like tooltip to children? That way we don't have to manually hide the children as well
        this.slot.setVisible(visible);
        this.slotDisplay.setVisible(visible);
        this.toggleButton.setVisible(visible);
    }

    @Override
    public void tick() {
        setVisible(getFilter() != null);
        super.tick();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        onPress(event);
    }

    private boolean onPress(InputWithModifiers input) {
        int actualIndex = filterIndex.getAsInt() + index;
        onPress.accept(getFilter(filterManager, actualIndex), actualIndex);
        return true;
    }

    protected void extractButtonBackground(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, SPRITES.get(isActive(), isHighlighted()), getX(), getY(), getWidth(), getHeight(), CommonColors.WHITE);
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        extractButtonBackground(graphics);
        int x = getX();
        int y = getY();
        IFilter<?> filter = getFilter();
        if (filter != prevFilter) {
            slotDisplay.updateStackList();
            prevFilter = filter;
        }
        Component filterDescriptor = switch (filter) {
            case IItemStackFilter<?> item -> item.getItemType().getHoverName();
            case ITagFilter<?> tag -> TextComponentUtil.getString(tag.getTagName());
            case IModIDFilter<?> modId -> TextComponentUtil.getString(modId.getModID());
            case OredictionificatorFilter<?, ?, ?> oredictionificatorFilter -> TextComponentUtil.getString(oredictionificatorFilter.getFilterText());
            case null, default -> null;
        };
        int textWidth = toggleButton.getX() - x - 20;
        if (filterDescriptor != null) {
            drawScrollingString(graphics, filterDescriptor, x + 19, y + 3, TextAlignment.LEFT, titleTextColor(), textWidth, 3, false);
        }

        if (filter instanceof SorterFilter<?> sorterFilter) {
            int colorX = x + 22;
            int colorY = x + 13;
            graphics.outline(colorX, colorY, 6, 6, 0xFF393939);
            if (sorterFilter.color != null) {
                graphics.fill(colorX + 1, colorY + 1, colorX + 5, colorY + 5, sorterFilter.color.getPackedColor());
            }

            Component color = sorterFilter.color == null ? MekanismLang.NO_COLOR.translate() : sorterFilter.color.getName();
            drawScaledScrollingString(graphics, color, x + 27, y + 12, TextAlignment.LEFT, titleTextColor(), textWidth - 8, 3, false, 0.7F);
        } else if (filter instanceof OredictionificatorItemFilter oreDictFilter) {
            ItemResource result = oreDictFilter.getResult();
            Component text = TextComponentUtil.build(result, " (", result.toStack().getCreatorModId(), ")");
            drawScaledScrollingString(graphics, text, x + 19, y + 12, TextAlignment.LEFT, titleTextColor(), textWidth, 3, false, 0.7F);
        } else if (filter instanceof QIOItemStackFilter itemFilter) {
            if (itemFilter.fuzzyMode) {
                drawScaledScrollingString(graphics, MekanismLang.FUZZY_MODE.translate(), x + 19, y + 12, TextAlignment.LEFT, titleTextColor(), textWidth, 3, false, 0.7F);
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        //From AbstractButton with an additional check of validating that it is focused
        if (isActive() && isFocused() && event.isSelection()) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            return onPress(event);
        }
        return super.keyPressed(event);
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        playButtonClickSound(soundHandler);
    }

    @Override
    protected boolean isValidLeaf() {
        return true;
    }
}