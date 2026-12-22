package mekanism.client.gui.item;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.GuiArrowSelection;
import mekanism.client.gui.element.GuiInnerScreen;
import mekanism.client.gui.element.button.MekanismButton;
import mekanism.client.gui.element.scroll.GuiScrollBar;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.FluidTextureType;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.item.SeismicReaderContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jetbrains.annotations.UnknownNullability;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public class GuiSeismicReader extends GuiMekanism<SeismicReaderContainer> {

    private final List<BlockInfo<?>> blockList = new ArrayList<>();
    private final Reference2IntOpenHashMap<Block> blockFrequencies = new Reference2IntOpenHashMap<>();
    private final Reference2IntOpenHashMap<FluidResource> fluidFrequencies = new Reference2IntOpenHashMap<>();
    private final int minHeight;
    @Nullable
    private GuiScrollBar scrollBar;
    @UnknownNullability
    private MekanismButton upButton, downButton;

    public GuiSeismicReader(SeismicReaderContainer container, Inventory inv, Component title) {
        super(container, inv, title, DEFAULT_IMAGE_WIDTH - 26, DEFAULT_IMAGE_HEIGHT + 16);
        Player player = inv.player;
        Level level = player.level();
        this.minHeight = level.getMinY();
        BlockPos pos = player.blockPosition();
        //Calculate all the blocks in the column
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(pos.getX(), minHeight, pos.getZ()), pos)) {
            BlockState state = level.getBlockState(p);
            if (state.isAir()) {//Ensure all types of air are treated as air for calculations
                state = Blocks.AIR.defaultBlockState();
            }
            Block block = state.getBlock();
            blockFrequencies.addTo(block, 1);
            //Try to get the clone item stack as maybe it has one, though it might not have a corresponding block
            ItemStack stack = state.getCloneItemStack(p, level, false, player);
            if (stack.isEmpty()) {
                Fluid fluid = Fluids.EMPTY;
                if (block instanceof LiquidBlock liquidBlock) {
                    fluid = liquidBlock.fluid;
                } else if (block instanceof BubbleColumnBlock) {
                    fluid = level.getFluidState(p).getType();
                }
                if (fluid == Fluids.EMPTY) {
                    blockList.add(new BlockInfo<>(state, state, null));
                } else {
                    FluidResource fluidType = FluidResource.of(fluid);
                    blockList.add(new BlockInfo<>(state, fluidType, (graphics, f, x, y) -> {
                        TextureAtlasSprite texture = MekanismRenderer.getFluidTexture(f, FluidTextureType.STILL);
                        graphics.blitSprite(GuiPipeline.TEXTURED, texture, x, y, 16, 16, MekanismRenderer.color(f));
                    }));
                    fluidFrequencies.addTo(fluidType, 1);
                }
            } else {
                blockList.add(new BlockInfo<>(state, stack, GuiGraphicsExtractor::item));
                FluidState fluid = state.getFluidState();
                if (!fluid.isEmpty()) {//Take the fluid into account for frequency count
                    //TODO: Do we want to render the fact that it is fluid logged in some way?
                    fluidFrequencies.addTo(FluidResource.of(fluid.getType()), 1);
                }
            }
        }
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        addRenderableWidget(new GuiInnerScreen(this, 5, 11, 69, 50, () -> {
            // Get the name from the stack and render it
            int currentLayer = getCurrentLayer();
            if (currentLayer >= 0) {
                List<Component> text = new ArrayList<>(4);
                BlockInfo<?> blockInfo = blockList.get(currentLayer);
                BlockState state = blockInfo.state();
                Block block = state.getBlock();
                if (!(block instanceof LiquidBlock)) {
                    //If the block is a liquid, let the fluid handling display and calculate the quantity
                    //Note: Bubble columns, still get counted so that we display it is a bubble column, and how many there are
                    //TODO: Do we want to try and make it so that the first few lines of the block's name wraps instead of scrolls
                    // for very long names like waxed oxidized copper stairs?
                    text.add(block.getName());
                    text.add(MekanismLang.ABUNDANCY.translate(blockFrequencies.getInt(block)));
                }
                if (blockInfo.type() instanceof FluidResource fluidType) {//TODO: Improve this so it actually displays for fluid logged blocks
                    text.add(fluidType.getFluid().getDescription());
                    text.add(MekanismLang.ABUNDANCY.translate(fluidFrequencies.getInt(fluidType)));
                }
                return text;
            }
            return Collections.emptyList();
        }).padding(3));
        addRenderableWidget(new GuiInnerScreen(this, 77, 11, 51, 160));
        scrollBar = addRenderableWidget(new GuiScrollBar(this, 129, 25, 132, blockList::size, () -> 1));
        addRenderableWidget(new GuiArrowSelection(this, 79, 81, () -> TextComponentUtil.build(minHeight + getCurrentLayer())));
        upButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> scrollBar.adjustScroll(1))
              .squareBounds(129, 11, 14)
              .icon(Mekanism.rl("button/up"))
              .build());
        downButton = addRenderableWidget(MekanismButton.iconBuilder(this, _ -> scrollBar.adjustScroll(-1))
              .squareBounds(129, 157, 14)
              .icon(Mekanism.rl("button/down"))
              .build());
        updateButtonStates();
    }

    private int getCurrentLayer() {
        int currentSelection = scrollBar == null ? 0 : scrollBar.getCurrentSelection();
        return blockList.size() - currentSelection - 1;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateButtonStates();
    }

    private void updateButtonStates() {
        if (upButton != null && downButton != null && scrollBar != null) {
            upButton.active = scrollBar.getCurrentSelection() > 0;
            downButton.active = getCurrentLayer() > 0;
        }
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor graphics) {
        super.extractSlots(graphics);
        //Render at the tail of extractContents but before the layer for after items
        //TODO - V11: Eventually instead of just rendering the item stacks, it would be nice to be able to render the actual vertical column of blocks
        //Render the item stacks or fluids
        int currentLayer = getCurrentLayer();
        for (int i = 0; i < 9; i++) {
            int layer = currentLayer + (i - 4);
            if (0 <= layer && layer < blockList.size()) {
                BlockInfo<?> info = blockList.get(layer);
                if (info.renderTarget == null) {
                    continue;
                }
                int renderX = getLeftPos() + 95;
                int renderY = getTopPos() + 146 - 16 * i;
                if (i == 4) {
                    info.render(graphics, renderX, renderY);
                } else {
                    Matrix3x2fStack pose = graphics.pose();
                    pose.pushMatrix();
                    pose.translate(renderX, renderY);
                    if (i < 4) {
                        pose.translate(1.7F, 2.5F);
                    } else {
                        pose.translate(1.5F, 0);
                    }
                    pose.scale(0.8F, 0.8F);
                    info.render(graphics, 0, 0);
                    pose.popMatrix();
                }
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double xDelta, double yDelta) {
        return super.mouseScrolled(mouseX, mouseY, xDelta, yDelta) || scrollBar != null && scrollBar.adjustScroll(yDelta);
    }

    private record BlockInfo<TYPE>(BlockState state, TYPE type, @Nullable RenderTarget<TYPE> renderTarget) {

        public void render(GuiGraphicsExtractor graphics, int x, int y) {
            if (renderTarget != null) {
                renderTarget.render(graphics, type, x, y);
            }
        }
    }

    @FunctionalInterface
    private interface RenderTarget<TYPE> {

        void render(GuiGraphicsExtractor graphics, TYPE type, int x, int y);
    }
}