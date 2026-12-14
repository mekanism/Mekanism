package mekanism.client.gui.element;

import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.GuiVirtualSlot;
import mekanism.client.gui.element.window.GuiWindow;
import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

//TODO - 26.4: How does SlotGroup handle when this widget isn't "available"? And also check various vanilla calls to the slot method
public class VirtualSlotWidget<SLOT extends Slot & IVirtualSlot> extends WindowAwareSlotWidget {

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
        GuiWindow window = gui().getWindowHovering(mouseX, mouseY);
        if (window == null) {
            return gui().overNoButtons(null, mouseX, mouseY);
        }
        //If we are hovering over a window, check if the virtual slot is a child of the window
        boolean mouseOverButton = false;
        boolean containsSlot = false;
        for (GuiElement child : window.children()) {
            if (child instanceof GuiVirtualSlot v && v.isElementForSlot(slot())) {
                //TODO - 26.4: I think it used to be this, but that seems like it would check a bunch of extra things
                //return gui().overNoButtons(window, mouseX, mouseY);
                containsSlot = true;
            } else if (child.isHovered()) {
                mouseOverButton = true;
            }
        }
        return containsSlot && !mouseOverButton;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        //NO-OP, this will be rendered via extractWidgetRenderStateVirtual
    }

    /// Copy of [super#extractRenderState(GuiGraphicsExtractor)] but modified to support disabling rendering.
    public void extractVirtualWidgetRenderState(GuiGraphicsExtractor graphics) {
        SLOT slot = slot();
        if (slot.isActive()) {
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

            //TODO - 26.4: Should this be using some alternate position for the x and y for seed?
            int seed = slot.x + slot.y * gui().getImageWidth();
            if (slot.isFake()) {
                graphics.fakeItem(itemStackToRender, itemX, itemY, seed);
            } else {
                graphics.item(itemStackToRender, itemX, itemY, seed);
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