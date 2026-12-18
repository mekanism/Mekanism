package mekanism.client.gui.element.custom;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.text.TextComponentUtil;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.GuiUtils.TilingDirection;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.PersistentWidget;
import mekanism.client.gui.item.GuiDictionary.DictionaryTagType;
import mekanism.client.recipe_viewer.interfaces.IRecipeViewerGhostTarget;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.FluidTextureType;
import mekanism.common.Mekanism;
import mekanism.common.base.TagCache;
import mekanism.common.block.interfaces.IHasTileEntity;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.util.ItemAccessUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.resource.RegisteredResource;
import org.jspecify.annotations.Nullable;

public class GuiDictionaryTarget extends GuiElement implements IRecipeViewerGhostTarget {

    private final Map<DictionaryTagType, List<String>> tags = new EnumMap<>(DictionaryTagType.class);
    private final BiConsumer<GuiDictionaryTarget, Set<DictionaryTagType>> tagSetter;
    @Nullable
    private Object target;
    @Nullable
    private Tooltip lastTooltip;

    public GuiDictionaryTarget(IGuiWrapper gui, int x, int y, BiConsumer<GuiDictionaryTarget, Set<DictionaryTagType>> tagSetter) {
        super(gui, x, y, 16, 16);
        this.tagSetter = tagSetter;
    }

    public boolean hasTarget() {
        return target != null;
    }

    private void setTarget(@Nullable Object target) {
        this.target = target;
        this.lastTooltip = switch (target) {
            case null -> null;
            case ItemStack stack -> Tooltip.createForItem(Screen.getTooltipFromItem(Minecraft.getInstance(), stack), stack);
            case FluidStack stack -> {
                Player player = gui().getPlayer();
                List<Component> lines = stack.getTooltipLines(TooltipContext.of(gui().getLevel(), player), player, getTooltipFlag());
                Component narration = lines.size() > 1 ? CommonComponents.joinLines(lines.subList(1, lines.size())) : null;
                yield Tooltip.createForFluid(lines, narration, stack);
            }
            case ChemicalStack stack -> {
                Player player = gui().getPlayer();
                List<Component> lines = stack.getTooltipLines(TooltipContext.of(gui().getLevel(), player), player, getTooltipFlag());
                Component narration = lines.size() > 1 ? CommonComponents.joinLines(lines.subList(1, lines.size())) : null;
                yield Tooltip.createForObject(lines, narration, ItemStack.EMPTY, Optional.empty(), null, TooltipDisplay.DEFAULT);
            }
            default -> Tooltip.create(TextComponentUtil.build(this.target));
        };
    }

    @Override
    protected void extractElementRenderState(GuiGraphicsExtractor graphics) {
        super.extractElementRenderState(graphics);
        if (target instanceof ItemStack stack) {
            graphics.item(stack, getX(), getY());
        } else if (target instanceof FluidStack stack) {
            if (!stack.isEmpty()) {
                GuiUtils.drawTiledSprite(graphics, getX(), getY(), width, height, MekanismRenderer.getFluidTexture(stack, FluidTextureType.STILL), TilingDirection.DOWN_RIGHT, MekanismRenderer.getColorARGB(stack));
            }
        } else if (target instanceof ChemicalStack stack) {
            GuiUtils.drawTiledSprite(graphics, getX(), getY(), width, height, MekanismRenderer.getChemicalTexture(stack), TilingDirection.DOWN_RIGHT, MekanismRenderer.color(stack));
        }
    }

    @Override
    protected void updateTooltip() {
        setTooltip(lastTooltip);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.hasShiftDown()) {
            if (target != null) {
                setTargetSlot(null);
            }
        } else {
            ItemStack stack = gui().getCarriedItem();
            if (!stack.isEmpty()) {
                setTargetSlot(stack);
            }
        }
    }

    public List<String> getTags(DictionaryTagType type) {
        return tags.getOrDefault(type, Collections.emptyList());
    }

    public void setTargetSlot(@Nullable Object newTarget) {
        //Clear cached tags
        tags.clear();
        switch (newTarget) {
            case null -> setTarget(null);
            case ItemStack itemStack -> {
                if (itemStack.isEmpty()) {
                    setTarget(null);
                } else {
                    ItemStack stack = itemStack.copyWithCount(1);
                    setTarget(stack);
                    Item item = stack.getItem();
                    tags.put(DictionaryTagType.ITEM, TagCache.getItemTags(stack));
                    if (item instanceof BlockItem blockItem) {
                        Block block = blockItem.getBlock();
                        tags.put(DictionaryTagType.BLOCK, TagCache.getTagsAsStrings(block.builtInRegistryHolder()));
                        if (block instanceof IHasTileEntity || block.defaultBlockState().hasBlockEntity()) {
                            tags.put(DictionaryTagType.BLOCK_ENTITY_TYPE, TagCache.getTileEntityTypeTags(block));
                        }
                    }
                    //Entity type tags
                    EntityType<?> type = TypedEntityData.getType(stack);
                    if (type != null) {
                        tags.put(DictionaryTagType.ENTITY_TYPE, TagCache.getTagsAsStrings(type.getTags()));
                    }
                    //Enchantment tags
                    ItemEnchantments enchantments = stack.getAllEnchantments(gui().registryAccess().lookupOrThrow(Registries.ENCHANTMENT));
                    if (!enchantments.isEmpty()) {
                        tags.put(DictionaryTagType.ENCHANTMENT, TagCache.getTagsAsStrings(enchantments.keySet().stream().flatMap(Holder::tags).distinct()));
                    }
                    //Get any potion tags
                    PotionContents potionContents = itemStack.get(DataComponents.POTION_CONTENTS);
                    if (potionContents != null) {
                        potionContents.potion().ifPresent(potionHolder -> tags.put(DictionaryTagType.POTION, TagCache.getTagsAsStrings(potionHolder)));
                        Set<String> effectTags = new HashSet<>();
                        for (MobEffectInstance effect : potionContents.getAllEffects()) {
                            effectTags.addAll(TagCache.getTagsAsStrings(effect.getEffect().tags()));
                        }
                        tags.put(DictionaryTagType.MOB_EFFECT, List.copyOf(effectTags));
                    }
                    //Get any attribute tags
                    Set<Holder<Attribute>> attributes = new HashSet<>();
                    BiConsumer<Holder<Attribute>, AttributeModifier> attributeCollector = (holder, _) -> attributes.add(holder);
                    for (EquipmentSlot slotType : EquipmentSlot.VALUES) {
                        itemStack.forEachModifier(slotType, attributeCollector);
                    }
                    if (!attributes.isEmpty()) {
                        //Only add them though if it has any attributes at all
                        tags.put(DictionaryTagType.ATTRIBUTE, TagCache.getTagsAsStrings(attributes.stream()
                              .flatMap(Holder::tags)
                              .distinct()
                        ));
                    }
                    ItemAccess itemAccess = ItemAccessUtils.sideEffectFreeAccess(itemStack, 1);
                    //Get tags of any contained fluids
                    collectTags(DictionaryTagType.FLUID, Capabilities.FLUID.getCapability(itemAccess));
                    //Get tags of any contained chemicals
                    collectTags(DictionaryTagType.CHEMICAL, Capabilities.CHEMICAL.getCapability(itemAccess));
                    //TODO: Support other types of things?
                }
            }
            case FluidStack fluidStack -> {
                if (fluidStack.isEmpty()) {
                    setTarget(null);
                } else {
                    setTarget(fluidStack.copy());
                    tags.put(DictionaryTagType.FLUID, TagCache.getTagsAsStrings(fluidStack.typeHolder()));
                }
            }
            case ChemicalStack chemicalStack -> {
                if (chemicalStack.isEmpty()) {
                    setTarget(null);
                } else {
                    setTarget(chemicalStack.copy());
                    tags.put(DictionaryTagType.CHEMICAL, TagCache.getTagsAsStrings(chemicalStack.typeHolder()));
                }
            }
            default -> {
                Mekanism.logger.warn("Unable to get tags for unknown type: {}", newTarget);
                return;
            }
        }
        //Update the list being viewed
        tagSetter.accept(this, tags.keySet());
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    private <RESOURCE extends RegisteredResource<?>> void collectTags(DictionaryTagType tagType, @Nullable ResourceHandler<RESOURCE> handler) {
        if (handler != null) {
            tags.put(tagType, TagCache.getTagsAsStrings(IntStream.range(0, handler.size())
                  .mapToObj(handler::getResource)
                  .filter(typeInTank -> !typeInTank.isEmpty())
                  .flatMap(fs -> fs.typeHolder().tags())
                  .distinct()
            ));
        }
    }

    @Override
    public boolean hasPersistentData() {
        return true;
    }

    @Override
    public void syncFrom(PersistentWidget oldWidget) {
        super.syncFrom(oldWidget);
        GuiDictionaryTarget old = (GuiDictionaryTarget) oldWidget;
        setTarget(old.target);
        tags.putAll(old.tags);
    }

    @Override
    public IRecipeViewerGhostTarget.@Nullable IGhostIngredientConsumer getGhostHandler() {
        return new IGhostIngredientConsumer() {
            @Nullable
            @Override
            public Object supportedTarget(@Nullable Object ingredient) {
                return switch (ingredient) {
                    case ItemStack stack -> stack.isEmpty() ? null : stack;
                    case FluidStack stack -> stack.isEmpty() ? null : stack;
                    case ChemicalStack stack -> stack.isEmpty() ? null : stack;
                    case null, default -> null;
                };
            }

            @Override
            public void accept(Object ingredient) {
                setTargetSlot(ingredient);
            }
        };
    }
}