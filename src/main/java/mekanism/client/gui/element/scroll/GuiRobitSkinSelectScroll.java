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
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: Keyboard navigation?
public class GuiRobitSkinSelectScroll extends GuiElement implements Updatable {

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
    private int hoveredSlotX = -1;
    private int hoveredSlotY = -1;

    public GuiRobitSkinSelectScroll(IGuiWrapper gui, int x, int y, EntityRobit robit, Supplier<@Nullable List<ResourceKey<RobitSkin>>> unlockedSkins) {
        super(gui, x, y, INNER_DIMENSIONS + 12, INNER_DIMENSIONS);
        this.selectedSkin = robit.getSkinId();
        this.unlockedSkins = unlockedSkins;
        //TODO - 26.4: Instead of having this be a child, should we just extend a scrollable class?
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

    /// Similar to [net.minecraft.client.gui.components.AbstractSelectionList#update(DeltaTracker)]
    @Override
    public void update(DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        //Safety check to make sure resources aren't being reloaded or some other overlay is being displayed
        //TODO: This check was copied from AbstractSelectionList, is it necessary?
        if (minecraft.gui.overlay() == null && isHovered()) {
            int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
            int mouseY = (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
            //If we are hovering the element, check if we are hovering the specific sub part of it
            int x = getX();
            int y = getY();
            int slotX = (mouseX - x) / SLOT_DIMENSIONS, slotY = (mouseY - y) / SLOT_DIMENSIONS;
            if (slotX >= 0 && slotY >= 0 && slotX < SLOT_COUNT && slotY < SLOT_COUNT) {
                int slotStartX = x + slotX * SLOT_DIMENSIONS, slotStartY = y + slotY * SLOT_DIMENSIONS;
                if (mouseX >= slotStartX && mouseX < slotStartX + SLOT_DIMENSIONS && mouseY >= slotStartY && mouseY < slotStartY + SLOT_DIMENSIONS) {
                    this.hoveredSlotX = slotX;
                    this.hoveredSlotY = slotY;
                    return;
                }
            }
        }
        this.hoveredSlotX = -1;
        this.hoveredSlotY = -1;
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
                int slotComponentX = i % SLOT_COUNT;
                int slotComponentY = i / SLOT_COUNT;
                int slotX = slotComponentX * SLOT_DIMENSIONS;
                int slotY = slotComponentY * SLOT_DIMENSIONS;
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
                    int slotStartX = getX() + slotX;
                    int slotStartY = getY() + slotY;
                    graphics.submitPictureInPictureRenderState(new RobitSkinPreviewPiP.State(
                          slotStartX, slotStartY,
                          SLOT_DIMENSIONS,
                          graphics.peekScissorStack(),
                          rotation,
                          RobitSkinManager.get().getBaked(skinLookup.skin(), texture)
                    ));
                    //If we are hovering the element, check if we are hovering the specific sub part of it
                    if (hoveredSlotX == slotComponentX && hoveredSlotY == slotComponentY) {
                        //Only draw the selection hover layer if we are actually rendering over a slot
                        graphics.fill(slotStartX, slotStartY, slotStartX + SLOT_DIMENSIONS, slotStartY + SLOT_DIMENSIONS, 0x70FFEA00);
                    }
                } else {
                    renderSlotBackground(graphics, slotX, slotY, GuiElementHolder.HOLDER);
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
    public ScreenRectangle getTooltipRectangle() {
        return cachedTooltipRect == null ? super.getTooltipRectangle() : cachedTooltipRect;
    }

    @Override
    protected void updateTooltip() {
        ResourceKey<RobitSkin> skin = null;
        List<ResourceKey<RobitSkin>> skins = getUnlockedSkins();
        if (skins != null && hoveredSlotX >= 0 && hoveredSlotY >= 0) {
            int slot = (hoveredSlotY + scrollBar.getCurrentSelection()) * SLOT_COUNT + hoveredSlotX;
            if ((hoveredSlotY + scrollBar.getCurrentSelection()) * SLOT_COUNT + hoveredSlotX < skins.size()) {
                cachedTooltipRect = new ScreenRectangle(getX() + hoveredSlotX * SLOT_DIMENSIONS, getY() + hoveredSlotY * SLOT_DIMENSIONS, SLOT_DIMENSIONS, SLOT_DIMENSIONS);
                skin = skins.get(slot);
            }
        }
        if (skin == null) {
            lastTooltip = null;
            cachedTooltipRect = null;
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
        List<ResourceKey<RobitSkin>> skins = getUnlockedSkins();
        if (skins != null) {
            int slotX = (int) ((event.x() - getX()) / SLOT_DIMENSIONS), slotY = (int) ((event.y() - getY()) / SLOT_DIMENSIONS);
            if (slotX >= 0 && slotY >= 0 && slotX < SLOT_COUNT && slotY < SLOT_COUNT) {
                int slot = (slotY + scrollBar.getCurrentSelection()) * SLOT_COUNT + slotX;
                if (slot < skins.size()) {
                    selectedSkin = skins.get(slot);
                }
            }
        }
    }
}