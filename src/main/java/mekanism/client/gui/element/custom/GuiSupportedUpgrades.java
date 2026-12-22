package mekanism.client.gui.element.custom;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import mekanism.api.MekanismRegistries.Keys;
import mekanism.api.text.EnumColor;
import mekanism.api.upgrade.IUpgradeHelper;
import mekanism.api.upgrade.Upgrade;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElementHolder;
import mekanism.client.gui.element.MekanismWidget;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.client.render.IFancyFontRenderer;
import mekanism.common.MekanismLang;
import mekanism.common.lib.Color;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

public class GuiSupportedUpgrades extends MekanismWidget implements Updatable {

    private static final Component SUPPORTED = MekanismLang.UPGRADES_SUPPORTED.translate();
    private static final int ELEMENT_WIDTH = 167;
    private static final int PADDED_ELEMENT_WIDTH = ELEMENT_WIDTH - 2;
    private static final int ELEMENT_SIZE = 12;
    private static final int ROW_ROOM = PADDED_ELEMENT_WIDTH / ELEMENT_SIZE;

    private static int getFirstRowStart(IFancyFontRenderer fontRenderer) {
        return Math.min(fontRenderer.font().width(SUPPORTED) + 1, PADDED_ELEMENT_WIDTH);
    }

    private static int getFirstRowRoom(int firstRowStart) {
        return (PADDED_ELEMENT_WIDTH - firstRowStart) / ELEMENT_SIZE;
    }

    public static int calculateNeededRows(IGuiWrapper gui) {
        int count = gui.registryAccess().lookupOrThrow(Keys.UPGRADES).size();
        if (count == 0) {
            return 1;
        }
        int firstRowRoom = getFirstRowRoom(getFirstRowStart(gui));
        if (count <= firstRowRoom) {
            return 1;
        }
        count -= firstRowRoom;
        return 2 + count / ROW_ROOM;
    }

    private final Supplier<@Nullable Registry<Upgrade>> upgradeRegistry;
    private final TagKey<Upgrade> supportedUpgrades;
    private final int firstRowRoom;
    private final int firstRowStart;

    private List<Component> lastInfo = Collections.emptyList();
    @Nullable
    private Tooltip lastTooltip;
    @Nullable
    private ScreenRectangle cachedTooltipRect;
    private int hoveredIndex = -1;

    public GuiSupportedUpgrades(IGuiWrapper gui, int x, int y, TagKey<Upgrade> supportedUpgrades, Supplier<@Nullable Registry<Upgrade>> upgradeRegistry) {
        super(gui, x, y, ELEMENT_WIDTH, ELEMENT_SIZE * calculateNeededRows(gui) + 2);
        this.supportedUpgrades = supportedUpgrades;
        this.upgradeRegistry = upgradeRegistry;
        this.firstRowStart = getFirstRowStart(this);
        this.firstRowRoom = getFirstRowRoom(this.firstRowStart);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //Draw the background
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiElementHolder.HOLDER, getX(), getY(), getWidth(), getHeight());
        int backgroundColor = Color.argb(GuiElementHolder.getBackgroundColor()).alpha(0.5).argb();
        Registry<Upgrade> upgrades = upgradeRegistry.get();
        if (upgrades != null) {
            for (int i = 0, size = upgrades.size(); i < size; i++) {
                Reference<Upgrade> upgrade = upgrades.get(i).orElse(null);
                if (upgrade != null) {
                    UpgradePos pos = getUpgradePos(i);
                    int xPos = getX() + 1 + pos.x;
                    int yPos = getY() + 1 + pos.y;
                    gui().renderItem(graphics, IUpgradeHelper.INSTANCE.asStack(upgrade), xPos, yPos, 0.75F);
                    if (!upgrade.is(supportedUpgrades)) {
                        //Make the upgrade appear faded if it is not supported
                        graphics.fill(xPos, yPos, xPos + ELEMENT_SIZE, yPos + ELEMENT_SIZE, backgroundColor);
                    }
                }
            }
        }
        //Note: We don't have to specify where the upgrades start, because the upgrades get moved out of the way. This is only a scrolling string
        // in case the translation needs more space than the entire width of the first row
        drawScrollingString(graphics, SUPPORTED, getX(), getY() + 3, TextAlignment.LEFT, titleTextColor(), 2, false);
    }

    /// Similar to [net.minecraft.client.gui.components.AbstractSelectionList#update(DeltaTracker)]
    @Override
    public void update(DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        //Safety check to make sure resources aren't being reloaded or some other overlay is being displayed
        //TODO: This check was copied from AbstractSelectionList, is it necessary?
        if (minecraft.gui.overlay() == null) {
            int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
            int mouseY = (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
            int relativeMouseX = mouseX - getX() - 1;
            int relativeMouseY = mouseY - getY() - 1;
            Registry<Upgrade> upgrades = upgradeRegistry.get();
            int size = upgrades == null ? 0 : upgrades.size();
            if (size > 0 && relativeMouseX >= 0 && relativeMouseX < PADDED_ELEMENT_WIDTH && relativeMouseY >= 0 && relativeMouseY < ELEMENT_SIZE * (getRow(size - 1) + 1)) {
                int targetRow = relativeMouseY / ELEMENT_SIZE;
                if (targetRow == 0) {
                    relativeMouseX -= firstRowStart;
                    this.hoveredIndex = relativeMouseX / ELEMENT_SIZE;
                } else {
                    this.hoveredIndex = firstRowRoom + ROW_ROOM * (targetRow - 1) + relativeMouseX / ELEMENT_SIZE;
                }
                return;
            }
        }
        this.hoveredIndex = -1;
    }

    @Override
    protected ScreenRectangle getTooltipRectangle() {
        return cachedTooltipRect == null ? super.getTooltipRectangle() : cachedTooltipRect;
    }

    @Override
    protected void updateTooltip() {
        if (this.hoveredIndex >= 0) {
            Registry<Upgrade> upgrades = upgradeRegistry.get();
            //Note: Registry#get returns an empty optional
            Reference<Upgrade> holder = upgrades == null ? null : upgrades.get(this.hoveredIndex).orElse(null);
            if (holder != null) {
                Upgrade upgrade = holder.value();
                Component upgradeName = MekanismLang.UPGRADE_TYPE.translateColored(EnumColor.YELLOW, upgrade);
                List<Component> info;
                if (holder.is(supportedUpgrades)) {
                    info = List.of(upgradeName, upgrade.description());
                } else {
                    info = List.of(MekanismLang.UPGRADE_NOT_SUPPORTED.translateColored(EnumColor.RED, upgradeName), upgrade.description());
                }
                if (!info.equals(lastInfo)) {
                    lastInfo = info;
                    lastTooltip = TooltipUtils.create(info);
                    UpgradePos pos = getUpgradePos(this.hoveredIndex);
                    //Note: We only have to update the tooltip rect if the tooltip changed as we know none of the elements share the same tooltips
                    cachedTooltipRect = new ScreenRectangle(getX() + 1 + pos.x, getY() + 1 + pos.y, ELEMENT_SIZE, ELEMENT_SIZE);
                }
                setTooltip(lastTooltip);
                //We can break once we managed to find a tooltip to render
                return;
            }
        }
        lastInfo = Collections.emptyList();
        cachedTooltipRect = null;
        lastTooltip = null;
        clearTooltip();
    }

    private int getRow(int index) {
        return index < firstRowRoom ? 0 : 1 + (index - firstRowRoom) / ROW_ROOM;
    }

    private UpgradePos getUpgradePos(int index) {
        int row = getRow(index);
        if (row == 0) {
            //First row has x start a lot further in
            return new UpgradePos(firstRowStart + (index % firstRowRoom) * ELEMENT_SIZE, 0);
        }
        //Shift the index so that we don't have to deal with the weird first row in terms of counting
        index -= firstRowRoom;
        return new UpgradePos((index % ROW_ROOM) * ELEMENT_SIZE, row * ELEMENT_SIZE);
    }

    private record UpgradePos(int x, int y) {
    }
}