package mekanism.client.gui.element.slot;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

//TODO - 26.4: How does SlotGroup handle when this widget isn't "available"? And also check various vanilla calls to the slot method
public class VirtualSlotWidget<SLOT extends Slot & IVirtualSlot> extends WindowAwareSlotWidget {

    @Nullable
    private Integer cachedSeed;

    public VirtualSlotWidget(IGuiWrapper gui, SLOT slot, Minecraft minecraft, TooltipProvider tooltipProvider) {
        super(gui, slot, minecraft, tooltipProvider);
        slot.bindWidget(this);
    }

    @Override
    public final int getX() {
        return slot().getActualX() + gui().getLeftPos() - 1;
    }

    @Override
    public final int getY() {
        return slot().getActualY() + gui().getTopPos() - 1;
    }

    @Override
    public void updateX(int leftPos) {
        //Ensure the x position does not get changed
    }

    @Override
    @SuppressWarnings("unchecked")
    public SLOT slot() {
        return (SLOT) super.slot();
    }

    private boolean isVirtualSlotAvailable() {
        return slot().getLinkedWindow() instanceof GuiWindow linkedWindow && gui().hasWindow(linkedWindow);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return isVirtualSlotAvailable() && super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public void clickSlot(ContainerInput containerInput) {
        //Note: Technically this method can only ever be called if the slot is active (and thus available), but double check it anyway
        if (isVirtualSlotAvailable()) {
            super.clickSlot(containerInput);
        }
    }

    @Override
    public void onStopHovering() {
        //Note: Technically this method can only ever be called if the slot is active (and thus available), but double check it anyway
        if (isVirtualSlotAvailable()) {
            super.onStopHovering();
        }
    }

    @Override
    public boolean isActive() {
        //Virtual slots need special handling to allow for matching them to the window they may be attached to
        // A virtual slot is only considered as available if it is linked to the window, and the window hasn't been closed
        return super.isActive() && isVirtualSlotAvailable();
    }

    @Override
    protected boolean noWindowBlocking(double mouseX, double mouseY) {
        GuiWindow window = gui().getWindowHovering();
        if (window == null) {
            return overNoBlockingElements();
        }
        //If we are hovering over a window, check if the virtual slot is a child of the window
        boolean mouseOverButton = false;
        boolean containsSlot = false;
        for (AbstractWidget child : window.children()) {
            if (child instanceof GuiVirtualSlot v) {
                if (v.isElementForSlot(slot())) {
                    containsSlot = true;
                } else if (v.isHovered()) {
                    mouseOverButton = true;
                }
            } else if (isBlockingElement(child)) {
                mouseOverButton = true;
            }
        }
        return containsSlot && !mouseOverButton;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //NO-OP, this will be rendered via extractWidgetRenderStateVirtual
    }

    /// Copy of [super#extractWidgetRenderState(GuiGraphicsExtractor)] but modified to support disabling rendering.
    public void extractVirtualWidgetRenderState(GuiGraphicsExtractor graphics) {
        SLOT slot = slot();
        if (slot.isActive()) {
            if (gui() instanceof AbstractContainerScreen<?> screen) {
                //Update the quick crafting before rendering, similar to what vanilla does when rendering the slot normally
                screen.updateQuickCrafting(this);
            }

            int itemX = getX() + 1;
            int itemY = getY() + 1;
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
            //Changed to query if we can render the stack
            ItemStack itemStackToRender = getStackToRender();
            if (itemStackToRender.isEmpty()) {
                Identifier icon = slot.getNoItemIcon();
                if (icon != null) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, icon, itemX, itemY, 16, 16);
                    extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
                    return;
                }
            }

            if (this.overrideItemStack != null) {
                graphics.fill(itemX, itemY, itemX + 16, itemY + 16, GuiSlot.DEFAULT_HOVER_COLOR);
            }

            if (cachedSeed == null) {
                //Cache the seed for where the slots were when first rendered so that it is consistent but provides a little bit more variety than always using the base of zero
                cachedSeed = slot.getActualX() + slot.getActualY() * gui().getImageWidth();
            }
            if (slot.isFake()) {
                graphics.fakeItem(itemStackToRender, itemX, itemY, cachedSeed);
            } else {
                graphics.item(itemStackToRender, itemX, itemY, cachedSeed);
            }

            graphics.itemDecorations(gui().font(), itemStackToRender, itemX, itemY, this.overrideItemCount);
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
        }
    }

    public ItemStack getStackToRender() {
        SLOT slot = slot();
        if (slot.canRenderStack()) {
            return this.overrideItemStack == null ? slot.getItem() : this.overrideItemStack;
        }
        return ItemStack.EMPTY;
    }
}