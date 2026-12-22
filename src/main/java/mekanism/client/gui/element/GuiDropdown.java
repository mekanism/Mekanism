package mekanism.client.gui.element;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.MultiLayerRenderable;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.inventory.GuiComponents.IDropdownEnum;
import mekanism.common.registries.MekanismSounds;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public class GuiDropdown<TYPE extends Enum<TYPE> & IDropdownEnum<TYPE>> extends MekanismWidget implements MultiLayerRenderable, PersistentWidget, Updatable {

    private static final int ELEMENT_HEIGHT = 12;
    private static final int ICON_SIZE = 6;
    //one for the screen border, one for the hover border, and one more to have a spot between the hover border and the icon
    private static final int ICON_OFFSET = ICON_SIZE + 3;

    private final Map<TYPE, Tooltip> typeTooltips;
    private final Consumer<TYPE> handler;
    private final Supplier<TYPE> curType;
    private final TYPE[] options;

    @Nullable
    private ScreenRectangle cachedTooltipRect;

    private int hoveredIndex = -1;
    private long msOpened;
    private boolean isOpen;

    public GuiDropdown(IGuiWrapper gui, int x, int y, int width, Class<TYPE> enumClass, Supplier<TYPE> curType, Consumer<TYPE> handler) {
        super(gui, x, y, width, ELEMENT_HEIGHT);
        this.curType = curType;
        this.handler = handler;
        this.options = enumClass.getEnumConstants();
        this.typeTooltips = new EnumMap<>(enumClass);
        this.active = true;
    }

    @Override
    public boolean hasRenderingAboveItems() {
        return isOpen;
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
            if (isOpen && mouseX >= getX() && mouseX < getRight() && mouseY >= getY() + 11 && mouseY < getBottom()) {
                this.hoveredIndex = Math.clamp((mouseY - getY() - 11) / 10, 0, options.length - 1);
                return;
            }
        }
        this.hoveredIndex = -1;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused && isOpen) {
            setOpen(false);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        super.onClick(event, isDoubleClick);
        if (isOpen) {
            if (hoveredIndex != -1) {
                handler.accept(options[hoveredIndex]);
            }
            setOpen(false);
        } else {
            //Open the dropdown if it isn't already open
            setOpen(true);
        }
    }

    private void drawOptionName(GuiGraphicsExtractor graphics, TYPE option, int y, boolean alwaysDisplayed) {
        //Note: We add one for if we are rendering with an icon so that we allow going closer to the icon
        int maxWidth = option.getIcon() == null ? getWidth() : getWidth() - ICON_OFFSET + 1;
        drawScaledScrollingString(graphics, option.getShortName(), getX(), getY() + y, TextAlignment.LEFT, screenTextColor(), maxWidth, 10, 3, false,
              0.8F, alwaysDisplayed ? getTimeOpened() : msOpened);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        if (!isOpen) {
            extractCommon(graphics);
        }
    }

    private void extractCommon(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiInnerScreen.SCREEN, getX(), getY(), getWidth(), getHeight());
        TYPE current = curType.get();
        drawOptionName(graphics, current, 2, true);
        if (current.getIcon() != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, current.getIcon(), getRight() - ICON_OFFSET, getY() + 3, ICON_SIZE, ICON_SIZE);
        }
    }

    @Override
    public void extractWidgetRenderStateAfterItems(GuiGraphicsExtractor graphics) {
        extractCommon(graphics);
        if (isOpen) {
            if (hoveredIndex != -1) {
                graphics.outline(getX() + 1, getY() + ELEMENT_HEIGHT + hoveredIndex * 10, width - 2, 10, screenTextColor());
            }
            for (int i = 0; i < options.length; i++) {
                TYPE option = options[i];
                int elementY = ELEMENT_HEIGHT + 1 + 10 * i;
                drawOptionName(graphics, option, elementY, false);
                Identifier icon = option.getIcon();
                if (icon != null) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, icon, getX() + width - ICON_OFFSET, getY() + elementY + 1, ICON_SIZE, ICON_SIZE);
                }
            }
        }
    }

    @Override
    protected ScreenRectangle getTooltipRectangle() {
        return cachedTooltipRect == null ? super.getTooltipRectangle() : cachedTooltipRect;
    }

    @Override
    protected void updateTooltip() {
        if (hoveredIndex != -1) {
            cachedTooltipRect = new ScreenRectangle(getX() + 1, getY() + ELEMENT_HEIGHT + hoveredIndex * 10, width - 2, 10);
            setTooltip(typeTooltips.computeIfAbsent(options[hoveredIndex], t -> TooltipUtils.create(t.getTooltip())));
        } else {
            clearTooltip();
            cachedTooltipRect = null;
        }
    }

    @Override
    public void playDownSound(SoundManager soundHandler) {
        soundHandler.play(SimpleSoundInstance.forUI(MekanismSounds.BEEP_ON, 1, 1));
    }

    private void setOpen(boolean open) {
        if (isOpen != open) {
            isOpen = open;
            if (isOpen) {
                height += options.length * 10 + 1;
                msOpened = Util.getMillis();
            } else {
                height = ELEMENT_HEIGHT;
            }
        }
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        GuiDropdown<?> old = (GuiDropdown<?>) oldWidget;
        if (old.isOpen) {
            //Sync the fact it is open, and how long it has been open for
            isOpen = true;
            height += options.length * 10 + 1;
            msOpened = old.msOpened;
        }
    }
}
