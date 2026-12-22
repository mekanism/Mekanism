package mekanism.client.gui.element.button;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import mekanism.api.text.EnumColor;
import mekanism.api.text.ILangEntry;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.moveable.IMoveableWidget;
import mekanism.client.gui.element.moveable.MoveableWidgetPositioning;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.lib.Color;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import org.jspecify.annotations.Nullable;

public class MekanismButton extends Button implements IMoveableWidget {

    private final MoveableWidgetPositioning widgetPositioning;
    private final Consumer<InputWithModifiers> onLeftClick;
    @Nullable
    private final Consumer<InputWithModifiers> onRightClick;
    private final Supplier<@Nullable Identifier> icon;
    @Nullable
    private final WidgetSprites buttonBackground;
    private final IntSupplier blitColor;
    @Nullable
    private final Supplier<@Nullable Tooltip> tooltipUpdater;

    public MekanismButton(MekanismButton.Builder<?> builder) {
        this.widgetPositioning = new MoveableWidgetPositioning(builder.gui, builder.x(), builder.y());
        this.onLeftClick = builder.onLeftClick;
        this.onRightClick = builder.onRightClick;
        this.buttonBackground = builder.background;
        this.icon = builder.icon;
        this.blitColor = builder.blitColor;
        this.tooltipUpdater = builder.tooltipUpdater;
        super(builder);
        setPosition(widgetPositioning.gui().getLeftPos() + widgetPositioning.relativeX(), widgetPositioning.gui().getTopPos() + widgetPositioning.relativeY());
    }

    @Override
    public MoveableWidgetPositioning moveableWidgetPositioning() {
        return widgetPositioning;
    }

    /// Override to ensure we also check that no window is blocking it
    @Override
    protected final boolean areCoordinatesInRectangle(double x, double y) {
        return areCoordinatesInRectangleBasic(x, y) && widgetPositioning.hasNoOverlappingWindow();
    }

    @Override
    public boolean areCoordinatesInRectangleBasic(double x, double y) {
        return super.areCoordinatesInRectangle(x, y);
    }

    @Override
    public boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return super.isValidClickButton(buttonInfo) || buttonInfo.isRightMouse() && onRightClick != null;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.isLeftMouse()) {
            super.onClick(event, isDoubleClick);
        } else if (event.isRightMouse() && onRightClick != null) {
            onRightClick.accept(event);
        }
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onLeftClick.accept(input);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        extractDefaultSprite(graphics);
        Identifier overlay = icon.get();
        if (overlay != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, overlay, getX(), getY(), getWidth(), getHeight());
        }
        Component text = getMessage();
        //Only attempt to draw the message if we have a message to draw
        if (!text.getString().isEmpty()) {
            extractText(graphics, text);
        }
    }

    protected void extractText(GuiGraphicsExtractor graphics, Component text) {
        int color = ARGB.color(alpha, getLabelTextColor());
        //Note: We add one to the button height as it is considered bounds, and we want to include the bottom pixel of the button in our calculations of where the text should land
        drawScrollingString(graphics, text, getX(), getY(), TextAlignment.CENTER, color, getWidth(), getHeight() + 1, 2, true, getTimeOpened());
    }

    @Override
    protected void extractDefaultSprite(GuiGraphicsExtractor graphics) {
        if (buttonBackground != null) {
            graphics.blitSprite(GuiPipeline.TEXTURED, buttonBackground.get(isActive(), isHighlighted()), getX(), getY(), getWidth(), getHeight(), blitColor.getAsInt());
        }
    }

    @Override
    @Deprecated
    protected void extractDefaultLabel(ActiveTextCollector output) {
        super.extractDefaultLabel(output);
    }

    protected boolean canDisplayTooltip() {
        return isActive() && isHighlighted();
    }

    @Override
    protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
        //Based on SlotWidget#extractTooltipForNextRenderPass
        if (canDisplayTooltip()) {
            if (tooltipUpdater != null) {
                setTooltip(tooltipUpdater.get());
            }
            super.extractTooltipForNextRenderPass(graphics);
        }
    }

    @Override
    public int getLabelTextColor() {
        if (labelTextColor != null) {
            return labelTextColor;
        }
        return isActive() ? activeButtonTextColor() : inactiveButtonTextColor();
    }

    public static MekanismButton closeButton(GuiWindow window) {
        return iconBuilder(window.gui(), _ -> window.close())
              .squareBounds(window.getRelativeX() + 6, window.getRelativeY() + 6, 8)
              .icon(Mekanism.rl("button/close"))
              .tooltip(MekanismLang.CLOSE)
              .build();
    }

    public static MekanismButton.Builder<?> backButtonBuilder(IGuiWrapper gui, Consumer<InputWithModifiers> onClick) {
        return iconBuilder(gui, onClick)
              .icon(Mekanism.rl("button/back"))
              .tooltip(TooltipUtils.BACK);
    }

    public static MekanismButton.Builder<?> builder(IGuiWrapper gui, ILangEntry langEntry, Consumer<InputWithModifiers> onClick) {
        return builder(gui, langEntry.translate(), onClick);
    }

    public static MekanismButton.Builder<?> builder(IGuiWrapper gui, Component component, Consumer<InputWithModifiers> onClick) {
        return new Builder<>(gui, component, onClick);
    }

    public static MekanismButton.Builder<?> iconBuilder(IGuiWrapper gui, Consumer<InputWithModifiers> onClick) {
        return new Builder<>(gui, CommonComponents.EMPTY, onClick);
    }

    public static class Builder<B extends MekanismButton.Builder<B>> extends Button.Builder<B> {

        private static final Identifier TOGGLE = Mekanism.rl("button/toggle");
        private static final Identifier TOGGLE_FLIPPED = Mekanism.rl("button/toggle_flipped");
        private static final Supplier<@Nullable Identifier> NO_ICON = () -> null;
        private static final IntSupplier NO_COLOR = () -> CommonColors.WHITE;
        private static final Button.OnPress IGNORED_PRESS = _ -> {
        };

        protected final IGuiWrapper gui;
        protected final Consumer<InputWithModifiers> onLeftClick;
        @Nullable
        protected Consumer<InputWithModifiers> onRightClick;
        @Nullable
        protected WidgetSprites background = GuiUtils.DEFAULT_BUTTON_BACKGROUND;
        protected Supplier<@Nullable Identifier> icon = NO_ICON;
        protected IntSupplier blitColor = NO_COLOR;
        @Nullable
        protected Supplier<@Nullable Tooltip> tooltipUpdater;

        protected Builder(IGuiWrapper gui, Component message, Consumer<InputWithModifiers> onLeftClick) {
            this.gui = gui;
            this.onLeftClick = onLeftClick;
            super(message, IGNORED_PRESS);
        }

        public B size(int size) {
            return size(size, size);
        }

        public B squareBounds(int relativeX, int relativeY, int size) {
            return bounds(relativeX, relativeY, size, size);
        }

        public B tooltip(Supplier<@Nullable Tooltip> tooltipUpdater) {
            this.tooltipUpdater = tooltipUpdater;
            return (B) this;
        }

        public B toggleTooltip(BooleanSupplier check, ILangEntry yes, ILangEntry no) {
            return toggleTooltip(check, yes.translate(), no.translate());
        }

        public B toggleTooltip(BooleanSupplier check, Component yes, Component no) {
            return toggleTooltip(check, Tooltip.create(yes), Tooltip.create(no));
        }

        public B toggleTooltip(BooleanSupplier check, Tooltip yes, Tooltip no) {
            return tooltip(() -> check.getAsBoolean() ? yes : no);
        }

        public B tooltip(ILangEntry tooltip) {
            return tooltip(tooltip.translate());
        }

        public B blitColor(EnumColor color) {
            return blitColor(() -> color);
        }

        public B blitColor(Supplier<@Nullable EnumColor> colorSupplier) {
            return blitColor(() -> {
                EnumColor color = colorSupplier.get();
                return color == null ? CommonColors.WHITE : color.getPackedColor();
            });
        }

        public B blitColor(IntSupplier color) {
            this.blitColor = color;
            return (B) this;
        }

        public B blitBasicColor(Supplier<@Nullable EnumColor> colorSupplier) {
            return blitColor(() -> {
                EnumColor color = colorSupplier.get();
                if (color == null) {
                    return CommonColors.WHITE;
                }
                //TODO: this seems silly. there should be no need for all the Color boxing/unboxing
                Color c = Color.rgb(color.getRgbCode());
                double[] hsv = c.hsvArray();
                hsv[1] = Math.max(0, hsv[1] - 0.1);
                hsv[2] = Math.min(1, hsv[2] + 0.1);
                return Color.hsv(hsv[0], hsv[1], hsv[2]).argb();
            });
        }

        public B onRightClick(Consumer<InputWithModifiers> onRightClick) {
            this.onRightClick = onRightClick;
            return (B) this;
        }

        public B background(@Nullable WidgetSprites background) {
            this.background = background;
            return (B) this;
        }

        public B toggleIcon(BooleanSupplier enabled) {
            return toggleIcon(enabled, TOGGLE, TOGGLE_FLIPPED);
        }

        public B toggleIcon(BooleanSupplier enabled, Identifier base, Identifier flipped) {
            return icon(() -> enabled.getAsBoolean() ? flipped : base);
        }

        public B icon(Identifier icon) {
            return icon(() -> icon);
        }

        public B icon(Supplier<Identifier> icon) {
            this.icon = icon;
            return (B) this;
        }

        @Override
        public MekanismButton build() {
            return new MekanismButton(this);
        }

        private int x() {
            return x;
        }

        private int y() {
            return y;
        }
    }
}