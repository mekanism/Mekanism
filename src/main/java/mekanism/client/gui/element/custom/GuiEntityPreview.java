package mekanism.client.gui.element.custom;

import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.MekanismWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class GuiEntityPreview extends MekanismWidget {

    private static final Vector3f PREVIEW_TRANSLATION = new Vector3f(0, 1, 0);
    private static final Quaternionf PREVIEW_ANGLE = new Quaternionf().rotateZ(Mth.PI);

    private final Supplier<? extends LivingEntityRenderState> preview;
    private final int scale;

    private float rotation;

    public GuiEntityPreview(IGuiWrapper gui, int x, int y, int width, int height, Supplier<? extends LivingEntityRenderState> preview) {
        super(gui, x, y, width, height);
        int size = Math.min(this.width, this.height);
        this.scale = size / 2;
        this.preview = preview;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, GuiInnerScreen.SCREEN, getX(), getY(), getWidth(), getHeight());
        LivingEntityRenderState preview = this.preview.get();
        //Apply our rotation to the render state (copied from InventoryScreen#renderEntityInInventory)
        preview.bodyRot = Mth.wrapDegrees(180.0F + rotation * 20.0F);
        preview.yRot = Mth.wrapDegrees(rotation * 20.0F);
        preview.xRot = 0;
        graphics.entity(preview, scale, PREVIEW_TRANSLATION, PREVIEW_ANGLE, null, getX(), getY(), getRight(), getBottom());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        super.onDrag(event, deltaX, deltaY);
        rotation = Mth.wrapDegrees(rotation - (float) (deltaX / 10));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isHovered()) {
            rotation = Mth.wrapDegrees(rotation + (float) scrollY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean isValidLeaf() {
        //TODO - 26.4: Can we get it so that this is rotatable with the arrow keys?
        return true;
    }
}