package mekanism.client.gui.element.scroll;

import com.mojang.math.Axis;
import java.util.List;
import java.util.function.Supplier;
import mekanism.api.math.MathUtils;
import mekanism.api.robit.RobitSkin;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.GuiElementHolder;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.model.robit.RobitSkinManager;
import mekanism.client.pip.RobitSkinPreviewPiP;
import mekanism.common.MekanismLang;
import mekanism.common.entity.EntityRobit;
import mekanism.common.registries.MekanismRobitSkins;
import mekanism.common.registries.MekanismRobitSkins.SkinLookup;
import mekanism.common.util.MekanismUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: Keyboard navigation?
public class GuiRobitSkinSelectScroll extends GuiElement {

    private static final int ROTATION_INCREMENT = 4;
    private static final int SLOT_DIMENSIONS = 48;
    private static final int SLOT_COUNT = 3;
    private static final int INNER_DIMENSIONS = SLOT_DIMENSIONS * SLOT_COUNT;

    private final GuiScrollBar scrollBar;

    private final Supplier<@Nullable List<ResourceKey<RobitSkin>>> unlockedSkins;
    private ResourceKey<RobitSkin> selectedSkin;
    private float rotation;
    private int ticks;
    @Nullable
    private ResourceKey<RobitSkin> lastSkin;
    @Nullable
    private Tooltip lastTooltip;
    @Nullable
    private ScreenRectangle cachedTooltipRect;

    public GuiRobitSkinSelectScroll(IGuiWrapper gui, int x, int y, EntityRobit robit, Supplier<@Nullable List<ResourceKey<RobitSkin>>> unlockedSkins) {
        super(gui, x, y, INNER_DIMENSIONS + 12, INNER_DIMENSIONS);
        this.selectedSkin = robit.getSkinId();
        this.unlockedSkins = unlockedSkins;
        scrollBar = addChild(new GuiScrollBar(gui, getRelativeX() + INNER_DIMENSIONS, getRelativeY(), INNER_DIMENSIONS,
              () -> getUnlockedSkins() == null ? 0 : Mth.ceil((double) getUnlockedSkins().size() / SLOT_COUNT), () -> SLOT_COUNT));
    }

    @Nullable
    private List<ResourceKey<RobitSkin>> getUnlockedSkins() {
        return unlockedSkins.get();
    }

    public ResourceKey<RobitSkin> getSelectedSkin() {
        return selectedSkin;
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        List<ResourceKey<RobitSkin>> skins = getUnlockedSkins();
        if (skins != null) {
            //Every ten ticks consider the skin to change
            int index = ticks / MekanismUtils.TICKS_PER_HALF_SECOND;
            float rot = Mth.rotLerp(graphics.partialTicks(), rotation - ROTATION_INCREMENT, rotation);
            Quaternionf rotation = Axis.YP.rotationDegrees(rot);
            int slotStart = scrollBar.getCurrentSelection() * SLOT_COUNT, max = SLOT_COUNT * SLOT_COUNT;
            for (int i = 0; i < max; i++) {
                int slotX = (i % SLOT_COUNT) * SLOT_DIMENSIONS, slotY = (i / SLOT_COUNT) * SLOT_DIMENSIONS;
                int slot = slotStart + i;
                if (slot < skins.size()) {
                    ResourceKey<RobitSkin> skin = skins.get(slot);
                    if (skin == selectedSkin) {
                        renderSlotBackground(graphics, slotX, slotY, GuiInnerScreen.SCREEN);
                    } else {
                        renderSlotBackground(graphics, slotX, slotY, GuiElementHolder.HOLDER);
                    }
                    SkinLookup skinLookup = MekanismRobitSkins.lookup(gui().registryAccess(), skins.get(slot));
                    List<Identifier> textures = skinLookup.textures();
                    //Translate to the proper position and do our best job at centering it
                    Identifier texture = MathUtils.getByIndexMod(textures, index);
                    graphics.submitPictureInPictureRenderState(new RobitSkinPreviewPiP.State(
                          getX() + slotX, getY() + slotY,
                          SLOT_DIMENSIONS,
                          graphics.peekScissorStack(),
                          rotation,
                          RobitSkinManager.get().getBaked(skinLookup.skin(), texture)
                    ));
                } else {
                    renderSlotBackground(graphics, slotX, slotY, GuiElementHolder.HOLDER);
                }
            }
            //Foreground
            if (isHovered()) {
                //If we are hovering the element, check if we are hovering the specific sub part of it
                int x = getX();
                int y = getY();
                int mouseX = graphics.mouseX();
                int mouseY = graphics.mouseY();
                //TODO - 26.4: Test this
                int slotX = (mouseX - x) / SLOT_DIMENSIONS, slotY = (mouseY - y) / SLOT_DIMENSIONS;
                if (slotX >= 0 && slotY >= 0 && slotX < SLOT_COUNT && slotY < SLOT_COUNT) {
                    int slotStartX = x + slotX * SLOT_DIMENSIONS, slotStartY = y + slotY * SLOT_DIMENSIONS;
                    if (mouseX >= slotStartX && mouseX < slotStartX + SLOT_DIMENSIONS && mouseY >= slotStartY && mouseY < slotStartY + SLOT_DIMENSIONS) {
                        int slot = (slotY + scrollBar.getCurrentSelection()) * SLOT_COUNT + slotX;
                        if (slot < skins.size()) {
                            //Only draw the selection hover layer if we are actually rendering over a slot
                            graphics.fill(slotStartX, slotStartY, slotStartX + SLOT_DIMENSIONS, slotStartY + SLOT_DIMENSIONS, 0x70FFEA00);
                        }
                    }
                }
            }
        }
    }

    private void renderSlotBackground(GuiGraphicsExtractor graphics, int slotX, int slotY, Identifier resource) {
        graphics.blitSprite(GuiPipeline.TEXTURED, resource, getX() + slotX, getY() + slotY, SLOT_DIMENSIONS, SLOT_DIMENSIONS);
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        rotation = Mth.wrapDegrees(rotation + ROTATION_INCREMENT);
    }

    @Override
    protected ScreenRectangle getTooltipRectangle() {
        return cachedTooltipRect == null ? super.getTooltipRectangle() : cachedTooltipRect;
    }

    @Override
    protected void updateTooltip(int mouseX, int mouseY) {
        ResourceKey<RobitSkin> skin = getSkin(mouseX, mouseY, true);
        if (skin == null) {
            lastTooltip = null;
        } else if (lastSkin != skin) {
            lastTooltip = Tooltip.create(MekanismLang.ROBIT_SKIN.translate(RobitSkin.getTranslatedName(skin)));
        }
        lastSkin = skin;
        setTooltip(lastTooltip);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return scrollBar.adjustScroll(scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        super.onClick(event, isDoubleClick);
        ResourceKey<RobitSkin> skin = getSkin(event.x(), event.y(), false);
        if (skin != null) {
            selectedSkin = skin;
        }
    }

    @Nullable
    private ResourceKey<RobitSkin> getSkin(double mouseX, double mouseY, boolean updateTooltipRect) {
        List<ResourceKey<RobitSkin>> skins = getUnlockedSkins();
        if (skins != null) {
            int slotX = (int) ((mouseX - getX()) / SLOT_DIMENSIONS), slotY = (int) ((mouseY - getY()) / SLOT_DIMENSIONS);
            if (slotX >= 0 && slotY >= 0 && slotX < SLOT_COUNT && slotY < SLOT_COUNT) {
                int slot = (slotY + scrollBar.getCurrentSelection()) * SLOT_COUNT + slotX;
                if (slot < skins.size()) {
                    if (updateTooltipRect) {
                        cachedTooltipRect = new ScreenRectangle(getX() + slotX * SLOT_DIMENSIONS, getY() + slotY * SLOT_DIMENSIONS, SLOT_DIMENSIONS, SLOT_DIMENSIONS);
                    }
                    return skins.get(slot);
                }
            }
        }
        if (updateTooltipRect) {
            cachedTooltipRect = null;
        }
        return null;
    }
}