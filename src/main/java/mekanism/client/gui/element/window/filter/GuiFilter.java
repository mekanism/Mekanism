package mekanism.client.gui.element.window.filter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import mekanism.api.text.EnumColor;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.slot.GuiSequencedSlotDisplay;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.gui.element.text.GuiTextField;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerGhostTarget.IGhostIngredientConsumer;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.content.filter.IFilter;
import mekanism.common.content.transporter.SorterFilter;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.filter.PacketEditFilter;
import mekanism.common.network.to_server.filter.PacketNewFilter;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.ITileFilterHolder;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: Trying to create a tag filter and just hitting enter seems to go back instead of actually processing the textbox input
public abstract class GuiFilter<FILTER extends IFilter<FILTER>, TILE extends TileEntityMekanism & ITileFilterHolder<? super FILTER>> extends GuiWindow
      implements GuiFilterHelper<TILE> {

    public static final Predicate<ItemStack> NOT_EMPTY = stack -> !stack.isEmpty();
    public static final Predicate<ItemStack> NOT_EMPTY_BLOCK = stack -> !stack.isEmpty() && stack.getItem() instanceof BlockItem;

    private final Component filterName;
    @Nullable
    protected final FILTER origFilter;
    protected final FILTER filter;
    protected final TILE tile;
    private final boolean isNew;

    protected Component status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
    protected GuiSequencedSlotDisplay slotDisplay;
    private int ticker;

    protected GuiFilter(IGuiWrapper gui, int x, int y, int width, int height, Component filterName, TILE tile, @Nullable FILTER origFilter) {
        super(gui, x, y, width, height, SelectedWindowData.UNSPECIFIED);
        this.tile = tile;
        this.origFilter = origFilter;
        this.filterName = filterName;
        if (origFilter == null) {
            isNew = true;
            filter = createNewFilter();
        } else {
            isNew = false;
            filter = origFilter.clone();
        }
        init();
        if (!isFocusOverlay()) {
            if (isNew && hasFilterSelect()) {
                //If it is a new filter, and we have a filter select screen add a back button instead of a close button
                addChild(MekanismButton.iconBuilder(gui, _ -> {
                          //Add the window for the filter select dialog to the parent gui
                          GuiFilterSelect<TILE> filterSelect = Objects.requireNonNull(getFilterSelect(this.tile),
                                "Returned that there was a filter select from hasFilterSelect, but didn't provide a selection window.");
                          gui().addWindow(filterSelect);
                          //And close the filter
                          close();
                      })
                      .squareBounds(getRelativeX() + 6, getRelativeY() + 6, 11)
                      .icon(Mekanism.rl("button/back"))
                      .tooltip(TooltipUtils.BACK)
                      .build());
            } else {
                super.addCloseButton();
            }
        }
        if (filter.hasFilter()) {
            slotDisplay.updateStackList();
        }
    }

    @Override
    protected int getTitlePadStart() {
        if (isNew && hasFilterSelect()) {
            //Extra padding for back button
            return super.getTitlePadStart() + 3;
        }
        return super.getTitlePadStart();
    }

    @Override
    protected void addCloseButton() {
        //No-op the super close button addition
    }

    @Override
    public FILTER getFilter() {
        return filter;
    }

    protected int getSlotOffset() {
        return 18;
    }

    protected int getScreenHeight() {
        return 42;
    }

    @Override
    public int getScreenWidth() {
        return 116;
    }

    protected int getLeftButtonX() {
        return getRelativeX() + width / 2 - 61;
    }

    protected void init() {
        int screenTop = getRelativeY() + 18;
        int screenBottom = screenTop + getScreenHeight();
        addChild(new GuiInnerScreen(gui(), getRelativeX() + 29, screenTop, getScreenWidth(), getScreenHeight(), this::getScreenText).clearFormat());
        addChild(MekanismButton.builder(gui(), isNew ? MekanismLang.BUTTON_CANCEL : MekanismLang.BUTTON_DELETE, _ -> {
                  if (origFilter != null) {
                      PacketUtils.sendToServer(PacketEditFilter.delete(this.tile.getBlockPos(), origFilter));
                  }
                  close();
              })
              .bounds(getLeftButtonX(), screenBottom + 2, 60, 20)
              .build());
        addChild(MekanismButton.builder(gui(), MekanismLang.BUTTON_SAVE, _ -> validateAndSave())
              .bounds(getLeftButtonX() + 62, screenBottom + 2, 60, 20)
              .build());
        GuiSlot slot = addChild(new GuiSlot(SlotType.NORMAL, gui(), getRelativeX() + 7, getRelativeY() + getSlotOffset()).setRenderHover(true).setGhostHandler(getGhostHandler()));
        Predicate<InputWithModifiers> slotClickHandler = getSlotClickHandler();
        if (slotClickHandler != null) {
            //Only set it if it isn't null so that we don't set the sound variable
            slot.click(slotClickHandler);
        }
        slotDisplay = addChild(new GuiSequencedSlotDisplay(gui(), getRelativeX() + 8, getRelativeY() + getSlotOffset() + 1, () -> filter.asSlotDisplay(gui().registryAccess())));
    }

    @Nullable
    protected Predicate<InputWithModifiers> getSlotClickHandler() {
        return null;
    }

    @Nullable
    protected IGhostIngredientConsumer getGhostHandler() {
        return null;
    }

    protected List<Component> getScreenText() {
        List<Component> list = new ArrayList<>();
        list.add(MekanismLang.STATUS.translate(status));
        return list;
    }

    protected void validateAndSave() {
        if (filter.hasFilter()) {
            saveFilter();
        } else {
            filterSaveFailed(getNoFilterSaveError());
        }
    }

    protected static <FILTER extends SorterFilter<FILTER>> void validateAndSaveSorterFilter(GuiFilter<FILTER, ?> guiFilter, @Nullable GuiTextField minField,
          @Nullable GuiTextField maxField) {
        //Note: This is here not in GuiSorterFilterHelper so that it can access the saveFilter/filterSaveFailed methods
        if (guiFilter.filter.hasFilter()) {
            if (minField == null || maxField == null || minField.getText().isEmpty() || maxField.getText().isEmpty()) {
                guiFilter.filterSaveFailed(MekanismLang.SORTER_FILTER_SIZE_MISSING);
            } else {
                int min = Integer.parseInt(minField.getText());
                int max = Integer.parseInt(maxField.getText());
                if (max >= min && max <= Item.ABSOLUTE_MAX_STACK_SIZE) {
                    guiFilter.filter.min = min;
                    guiFilter.filter.max = max;
                    guiFilter.saveFilter();
                } else if (min > max) {
                    guiFilter.filterSaveFailed(MekanismLang.SORTER_FILTER_MAX_LESS_THAN_MIN);
                } else { //max > Item.ABSOLUTE_MAX_STACK_SIZE || min > Item.ABSOLUTE_MAX_STACK_SIZE
                    guiFilter.filterSaveFailed(MekanismLang.SORTER_FILTER_OVER_SIZED, Item.ABSOLUTE_MAX_STACK_SIZE);
                }
            }
        } else {
            guiFilter.filterSaveFailed(guiFilter.getNoFilterSaveError());
        }
    }

    protected void filterSaveFailed(ILangEntry reason, Object... args) {
        status = reason.translateColored(EnumColor.DARK_RED, args);
        ticker = 5 * SharedConstants.TICKS_PER_SECOND;
    }

    protected void filterSaveSuccess() {
        status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
        ticker = 0;
    }

    @SuppressWarnings("Convert2Diamond")//Confuses IntelliJ about the nullability state
    protected void saveFilter() {
        if (isNew) {
            PacketUtils.sendToServer(new PacketNewFilter(tile.getBlockPos(), filter));
        } else {
            PacketUtils.sendToServer(new PacketEditFilter<FILTER>(tile.getBlockPos(), Objects.requireNonNull(origFilter), filter));
        }
        close();
    }

    protected abstract ILangEntry getNoFilterSaveError();

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        drawTitleText(graphics, (isNew ? MekanismLang.FILTER_NEW : MekanismLang.FILTER_EDIT).translate(filterName), getX(), getY() + 6);
    }

    @Override
    public void tick() {
        super.tick();
        if (ticker > 0) {
            ticker--;
        } else {
            status = MekanismLang.STATUS_OK.translateColored(EnumColor.DARK_GREEN);
        }
    }

    protected abstract FILTER createNewFilter();

    public static Predicate<InputWithModifiers> getHandleClickSlot(IGuiWrapper gui, Predicate<ItemStack> stackValidator, Consumer<ItemResource> itemConsumer) {
        return event -> {
            if (event.hasShiftDown()) {
                itemConsumer.accept(ItemResource.EMPTY);
            } else {
                ItemStack stack = gui.getCarriedItem();
                if (!stackValidator.test(stack)) {
                    return false;
                }
                itemConsumer.accept(ItemResource.of(stack));
            }
            return true;
        };
    }
}