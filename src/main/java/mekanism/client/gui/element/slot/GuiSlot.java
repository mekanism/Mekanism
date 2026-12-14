package mekanism.client.gui.element.slot;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.recipe_book.IGhostRecipeComponent;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerGhostTarget;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerIngredientHelper;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.slot.SlotOverlay;
import mekanism.common.inventory.warning.ISupportsWarning;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import mekanism.common.tile.interfaces.ISideConfiguration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class GuiSlot extends GuiElement implements IRecipeViewerGhostTarget, IGhostRecipeComponent, ISupportsWarning<GuiSlot>, IRecipeViewerIngredientHelper {

    private static final int INVALID_SLOT_COLOR = MekanismRenderer.getColorARGB(EnumColor.DARK_RED, 0.8F);
    public static final int DEFAULT_HOVER_COLOR = 0x80FFFFFF;
    private static final Identifier WARNING = Mekanism.rl("slot/warning");

    @Nullable
    private GhostSlot<ItemStack> ghostRecipeData;
    @Nullable
    private final SlotType slotType;
    @Nullable
    private Supplier<ItemStack> validityCheck;
    @Nullable
    private Supplier<ItemStack> storedStackSupplier;
    @Nullable
    private Supplier<@Nullable SlotOverlay> overlaySupplier;
    @Nullable
    private BooleanSupplier warningSupplier;
    @Nullable
    private IntSupplier overlayColorSupplier;
    @Nullable
    private SlotOverlay overlay;
    @Nullable
    private Function<GuiSlot, Tooltip> onHover;
    @Nullable
    private IClickable onClick;
    @Nullable
    private Supplier<Holder<SoundEvent>> clickSound;
    //Default to the value from SimpleSoundInstance.forUI
    private float clickVolume = 0.25F;
    private boolean renderHover;
    ///Hacky int to get around and draw the recipe book overlay properly for the precision sawmill. Do not touch.
    @Internal
    public int bigOutputIndex;

    @Nullable
    private IGhostIngredientConsumer ghostHandler;

    public GuiSlot(IGuiWrapper gui, int x, int y) {
        super(gui, x, y, SlotType.SLOT_SIZE, SlotType.SLOT_SIZE);
        this.slotType = null;
        active = false;
    }

    public GuiSlot(@Nullable SlotType type, IGuiWrapper gui, int x, int y) {
        this(type, gui, x, y, SlotType.SLOT_SIZE, SlotType.SLOT_SIZE);
    }

    public GuiSlot(@Nullable SlotType type, IGuiWrapper gui, int x, int y, int width, int height) {
        super(gui, x, y, width, height);
        this.slotType = type;
        active = false;
    }

    public GuiSlot validity(Supplier<ItemStack> validityCheck) {
        //TODO - 1.18: Evaluate if any of these validity things should be moved to the warning system
        this.validityCheck = validityCheck;
        return this;
    }

    @Override
    public GuiSlot warning(WarningType type, BooleanSupplier warningSupplier) {
        this.warningSupplier = ISupportsWarning.compound(this.warningSupplier, gui().trackWarning(type, warningSupplier));
        return this;
    }

    /// @apiNote For use when there is no validity check and this is a "fake" slot in that the container screen doesn't render the item by default.
    public GuiSlot stored(Supplier<ItemStack> storedStackSupplier) {
        this.storedStackSupplier = storedStackSupplier;
        return this;
    }

    public GuiSlot hover(Function<GuiSlot, Tooltip> onHover) {
        this.onHover = onHover;
        return this;
    }

    public GuiSlot click(IClickable onClick) {
        //Use default click sound and default volume from SimpleSoundInstance.forUI
        return click(onClick, 0.25F, () -> SoundEvents.UI_BUTTON_CLICK);
    }

    public GuiSlot click(IClickable onClick, float clickVolume, Holder<SoundEvent> clickSound) {
        return click(onClick, clickVolume, () -> clickSound);
    }

    public GuiSlot click(IClickable onClick, float clickVolume, @Nullable Supplier<Holder<SoundEvent>> clickSound) {
        this.clickSound = clickSound;
        this.clickVolume = clickVolume;
        this.onClick = onClick;
        return this;
    }

    public GuiSlot with(SlotOverlay overlay) {
        this.overlay = overlay;
        return this;
    }

    public GuiSlot overlayColor(@Nullable IntSupplier colorSupplier) {
        overlayColorSupplier = colorSupplier;
        return this;
    }

    public GuiSlot with(Supplier<@Nullable SlotOverlay> overlaySupplier) {
        this.overlaySupplier = overlaySupplier;
        return this;
    }

    public GuiSlot setRenderHover(boolean renderHover) {
        this.renderHover = renderHover;
        return this;
    }

    public GuiSlot setGhostHandler(@Nullable IGhostIngredientConsumer ghostHandler) {
        this.ghostHandler = ghostHandler;
        return this;
    }

    @Deprecated(forRemoval = true)//TODO - 26.4: Test these things render properly then remove call to this
    public GuiSlot setRenderAboveSlots() {
        //this.renderAboveSlots = true;
        return this;
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        if (clickSound != null) {
            soundHandler.play(SimpleSoundInstance.forUI(clickSound.get(), 1, clickVolume));
        }
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        if (slotType != null) {
            Identifier texture;
            if (warningSupplier != null && warningSupplier.getAsBoolean()) {
                texture = WARNING;
            } else {
                texture = slotType.getTexture();
            }
            graphics.blitSprite(GuiPipeline.TEXTURED, texture, getX(), getY(), width, height);
        }
        if (overlaySupplier != null) {
            overlay = overlaySupplier.get();
        }
        if (overlay != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, overlay.getTexture(), getX(), getY(), width, height);
        }
        drawContents(graphics);
        //TODO - 26.4: Does this need to be in extractElementRenderStateAfterItems?
        if (renderHover && isHovered()) {
            int xPos = getX() + 1;
            int yPos = getY() + 1;
            graphics.fill(xPos, yPos, xPos + 16, yPos + 16, DEFAULT_HOVER_COLOR);
        }
        if (overlayColorSupplier != null) {
            int xPos = getX() + 1;
            int yPos = getY() + 1;
            graphics.fill(xPos, yPos, xPos + 16, yPos + 16, overlayColorSupplier.getAsInt());
        }
    }

    protected void drawContents(GuiGraphicsExtractor graphics) {
        if (tryDrawGhost(graphics)) {
            //Skip normal rendering
            return;
        }
        if (validityCheck != null) {
            ItemStack invalid = validityCheck.get();
            if (!invalid.isEmpty()) {
                int xPos = getX() + 1;
                int yPos = getY() + 1;
                graphics.fill(xPos, yPos, xPos + 16, yPos + 16, INVALID_SLOT_COLOR);
                graphics.item(invalid, xPos, yPos);
            }
        } else if (storedStackSupplier != null) {
            ItemStack stored = storedStackSupplier.get();
            if (!stored.isEmpty()) {
                graphics.item(stored, getX() + 1, getY() + 1);
            }
        }
    }

    protected boolean tryDrawGhost(GuiGraphicsExtractor graphics) {
        if (ghostRecipeData == null) {
            return false;
        }
        ItemStack currentGhost = ghostRecipeData.getCurrent();
        int xPos = getX() + 1;
        int yPos = getY() + 1;
        if (ghostRecipeData.isResultSlot() && slotType == null) {
            if (bigOutputIndex == 1) {
                //Hacky way to draw the precision sawmill output correctly
                graphics.fill(xPos - 4, yPos - 4, xPos + 36, yPos + 20, 0x30FF0000);
            }
        } else {
            graphics.fill(xPos, yPos, xPos + 16, yPos + 16, 0x30FF0000);
        }
        graphics.fakeItem(currentGhost, xPos, yPos);
        if (ghostRecipeData.isResultSlot() && slotType == null) {
            if (bigOutputIndex == 1) {
                //Hacky way to draw the precision sawmill output correctly
                graphics.fill(xPos - 4, yPos - 4, xPos + 36, yPos + 20, 0x30FFFFFF);
            }
        } else {
            graphics.fill(xPos, yPos, xPos + 16, yPos + 16, 0x30FFFFFF);
        }
        if (ghostRecipeData.isResultSlot()) {
            graphics.itemDecorations(font(), currentGhost, xPos, yPos);
        } else {
            //If it isn't a result slot we still need to display the item count
            graphics.itemCount(font(), currentGhost, xPos, yPos, null);
        }
        return true;
    }

    @Override
    protected void updateTooltip() {
        Tooltip tooltip = null;
        if (ghostRecipeData != null) {
            ItemStack currentGhost = ghostRecipeData.getCurrent();
            List<Component> lines = Screen.getTooltipFromItem(Minecraft.getInstance(), currentGhost);
            tooltip = Tooltip.createForItem(lines, CommonComponents.joinLines(lines), currentGhost);
        } else if (onHover != null) {
            tooltip = onHover.apply(this);
        }
        if (tooltip == null && gui().getCarriedItem().is(MekanismItems.CONFIGURATOR) && gui() instanceof GuiMekanismTile<?, ?> gui &&
            gui.getTileEntity() instanceof ISideConfiguration config) {
            IInventorySlot inventorySlot = gui.getHoveredInventorySlot();
            if (inventorySlot != null) {
                ConfigInfo info = config.getConfig().getConfig(TransmissionType.ITEM);
                if (info != null) {
                    for (DataType type : info.getSupportedDataTypes()) {
                        if (info.getSlotInfo(type) instanceof InventorySlotInfo slotInfo && slotInfo.hasSlot(inventorySlot)) {
                            EnumColor color = type.getColor();
                            tooltip = Tooltip.create(MekanismLang.GENERIC_WITH_PARENTHESIS.translateColored(color, type, color.getName()));
                            break;
                        }
                    }
                }
            }
        }
        setTooltip(tooltip);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (onClick != null && isValidClickButton(event.buttonInfo())) {
            if (event.x() >= getX() + borderSize() && event.y() >= getY() + borderSize() && event.x() < getRight() - borderSize() && event.y() < getBottom() - borderSize()) {
                if (onClick.onClick(this, event, isDoubleClick)) {
                    playDownSound(Minecraft.getInstance().getSoundManager());
                    return true;
                }
                //If clicking the slot fails check super as maybe it has children that can handle clicks
            }
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Nullable
    @Override
    public IGhostIngredientConsumer getGhostHandler() {
        return ghostHandler;
    }

    @Override
    public int borderSize() {
        return 1;
    }

    @Override
    public boolean hasPersistentData() {
        return ghostRecipeData != null || super.hasPersistentData();
    }

    @Override
    public void syncFrom(GuiElement element) {
        super.syncFrom(element);
        ghostRecipeData = ((GuiSlot) element).ghostRecipeData;
    }

    @Override
    public void setGhostData(SlotDisplay contents, Iterable<SlotDisplay> recipeContext, ContextMap context, SlotSelectTime slotSelectTime, boolean isResultSlot) {
        List<ItemStack> entries = contents.resolveForStacks(context);
        if (entries.isEmpty()) {
            ghostRecipeData = null;
        } else {
            ghostRecipeData = new GhostSlot<>(entries, isResultSlot, slotSelectTime, 0);
        }
    }

    @Override
    public void clearGhostData() {
        ghostRecipeData = null;
    }

    @Override
    public boolean isActive() {
        //When there is ghost data treat it as active for isMouseOver checks
        return super.isActive() || isVisible() && ghostRecipeData != null;
    }

    @Override
    public Optional<?> getIngredient(double mouseX, double mouseY) {
        if (ghostRecipeData != null) {
            return Optional.of(ghostRecipeData.getCurrent());
        } else if (storedStackSupplier != null) {
            ItemStack stored = storedStackSupplier.get();
            if (!stored.isEmpty()) {
                return Optional.of(stored);
            }
        }
        return Optional.empty();
    }

    @Override
    public Rect2i getIngredientBounds(double mouseX, double mouseY) {
        return new Rect2i(getX() + 1, getY() + 1, 16, 16);
    }
}