package mekanism.client.gui.recipe_book;

import mekanism.api.chemical.ChemicalResource;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.GuiUtils.TilingDirection;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.FluidTextureType;
import mekanism.common.registration.impl.RecipeBookCategoryDeferredRegister.MekanismRecipeBookCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public class MekanismRecipeBookTabButton extends ItemTabButton {

    private final Object primaryIcon;
    @Nullable
    private final Object secondaryIcon;

    protected MekanismRecipeBookTabButton(TabManager tabManager, RecipeBookComponent.TabInfo tab, int width, int height, Component message, WidgetSprites sprites, ItemStack icon,
          @Nullable ItemStack secondaryIcon, int secondaryIconSpacing, int iconXOffset, int iconYOffset, int xOffsetWhenSelected) {
        super(tabManager, tab, width, height, message, sprites, icon, secondaryIcon, secondaryIconSpacing, iconXOffset, iconYOffset, xOffsetWhenSelected);
        if (tab.category() instanceof MekanismRecipeBookCategory mekanismBookCategory) {
            RegistryAccess registryAccess = Minecraft.getInstance().level.registryAccess();
            this.primaryIcon = mekanismBookCategory.category.getPrimaryIcon(registryAccess);
            this.secondaryIcon = mekanismBookCategory.category.getSecondaryIcon(registryAccess).orElse(null);
        } else {
            this.primaryIcon = icon;
            this.secondaryIcon = secondaryIcon;
        }
    }

    @Override
    protected boolean hasSecondaryIcon() {
        return this.secondaryIcon != null;
    }

    @Override
    protected void extractIconRendering(GuiGraphicsExtractor graphics, int iconX, int iconY) {
        //TODO - 26.4: Validate this
        /*int moveLeft = this.selected ? -2 : 0;
        if (secondaryIcon != null) {
            extractIcon(graphics, getX() + 14 + moveLeft, getY() + 5, secondaryIcon);
        }
        extractPrimaryIcon(graphics, moveLeft);*/
        //Render second first so that if it is a sprite it renders behind the primary
        if (secondaryIcon != null) {
            extractIcon(graphics, iconX + this.secondaryIconSpacing, iconY, secondaryIcon);
        }
        extractIcon(graphics, iconX, iconY, primaryIcon);
    }

    private void extractPrimaryIcon(GuiGraphicsExtractor graphics, int moveLeft) {
        int x = getX() + moveLeft + (secondaryIcon == null ? 9 : 3);
        extractIcon(graphics, x, getY() + 5, primaryIcon);
    }

    private void extractIcon(GuiGraphicsExtractor graphics, int x, int y, Object object) {
        switch (object) {
            case ItemStack stack -> graphics.fakeItem(stack, x, y);
            case FluidResource type -> extractSprite(graphics, x, y, MekanismRenderer.getFluidTexture(type, FluidTextureType.STILL), MekanismRenderer.getColorARGB(type));
            case ChemicalResource type -> extractSprite(graphics, x, y, MekanismRenderer.getChemicalTexture(type), MekanismRenderer.color(type));
            default -> {
            }
        }
    }

    private void extractSprite(GuiGraphicsExtractor graphics, int x, int y, TextureAtlasSprite sprite, int tint) {
        GuiUtils.drawTiledSprite(graphics, x, y, 16, 16, sprite, TilingDirection.UP_RIGHT, tint);
    }

    public static class Builder extends ItemTabButton.Builder {

        protected Builder(TabManager tabManager, RecipeBookComponent.TabInfo tab, WidgetSprites sprites) {
            super(tabManager, tab, sprites);
        }

        @Override
        public MekanismRecipeBookTabButton build() {
            return new MekanismRecipeBookTabButton(
                  this.tabManager,
                  (RecipeBookComponent.TabInfo) this.tab,
                  this.width,
                  this.height,
                  this.message,
                  this.sprites,
                  this.icon,
                  this.secondaryIcon,
                  this.secondaryIconSpacing,
                  this.iconXOffset,
                  this.iconYOffset,
                  this.xOffsetWhenSelected
            );
        }
    }
}