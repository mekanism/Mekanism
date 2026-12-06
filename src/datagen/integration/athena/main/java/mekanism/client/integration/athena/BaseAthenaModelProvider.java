package mekanism.client.integration.athena;

import com.mojang.datafixers.util.Either;
import earth.terrarium.athena.api.client.data.AthenaModelProvider;
import earth.terrarium.athena.api.client.models.AthenaBlockModel;
import earth.terrarium.athena.api.client.models.AthenaModelAttributes;
import earth.terrarium.athena.api.client.models.TintProvider;
import earth.terrarium.athena.api.client.utils.CtmMaterials;
import earth.terrarium.athena.api.client.utils.CtmState.BlockingMode;
import earth.terrarium.athena.api.client.utils.ModelConnectionCondition;
import earth.terrarium.athena.api.client.utils.ModelConnectionCondition.False;
import earth.terrarium.athena.impl.client.models.AthenaCompositeModel;
import earth.terrarium.athena.impl.client.models.ConnectedBlockModel;
import earth.terrarium.athena.impl.client.models.MultiVariantBlockModel;
import earth.terrarium.athena.impl.client.models.ctm.ConnectedTextureMap.DirectionalCtmProviders;
import earth.terrarium.athena.impl.client.models.ctm.CtmProvider;
import earth.terrarium.athena.impl.client.models.ctm.FourSliceCtmProvider;
import earth.terrarium.athena.impl.client.models.ctm.FourtySevenSliceCtmProvider;
import earth.terrarium.athena.impl.client.models.ctm.SingleSpriteCtmProvider;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import mekanism.common.integration.MekanismHooks;
import net.minecraft.client.data.models.blockstates.PropertyValueList;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

public abstract class BaseAthenaModelProvider extends AthenaModelProvider {

    private final String modid;

    protected BaseAthenaModelProvider(PackOutput output, String modid) {
        this.modid = modid;
        super(output);
    }

    protected Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(modid, path);
    }

    protected void add(Holder<Block> holder, AthenaBlockModel model) {
        add(holder.value(), model);
    }

    protected String texture(Holder<Block> holder) {
        return holder.key().identifier().getPath();
    }

    public record MultiLayerTexture(String texture, Optional<String> ledTexture, boolean ledIsConnected) {

        public MultiLayerTexture(String texture) {
            this(texture, Optional.empty(), false);
        }

        public static MultiLayerTexture simpleLed(String texture) {
            return simpleLed(texture, false);
        }

        public static MultiLayerTexture simpleLed(String texture, boolean ledIsConnected) {
            return new MultiLayerTexture(texture, Optional.of(texture + "_led"), ledIsConnected);
        }

        public AthenaBlockModel createModel(BaseAthenaModelProvider provider, ModelConnectionCondition connectsTo, BlockingMode blockingMode) {
            AthenaBlockModel baseModel = provider.simpleConnected(texture, true, connectsTo, blockingMode);
            if (ledTexture.isPresent()) {
                AthenaBlockModel ledModel;
                if (ledIsConnected) {
                    ledModel = provider.simpleConnected(ledTexture.get(), true, new AthenaModelAttributes(Optional.empty(), 15), connectsTo, blockingMode);
                } else {
                    ledModel = provider.unconnected(ledTexture.get(), 15);
                }
                return new AthenaCompositeModel(List.of(baseModel, ledModel));
            }
            return baseModel;
        }

    }

    protected <T extends Comparable<T>> void addBasicMultivariant(Holder<Block> holder, Property<T> property, Map<T, String> propertyTextures, TagKey<Block> connectsTo,
          BlockingMode blockingMode) {
        Map<T, MultiLayerTexture> mapped = new LinkedHashMap<>(propertyTextures.size());
        for (Entry<T, String> entry : propertyTextures.entrySet()) {
            mapped.put(entry.getKey(), new MultiLayerTexture(entry.getValue()));
        }
        addMultiLayerMultivariant(holder, property, mapped, connectsTo, blockingMode);
    }

    protected <T extends Comparable<T>> void addMultiLayerMultivariant(Holder<Block> holder, Property<T> property, Map<T, MultiLayerTexture> propertyTextures,
          TagKey<Block> connectsTo, BlockingMode blockingMode) {
        addMultiLayerMultivariant(holder, property, propertyTextures, new ModelConnectionCondition.Tag(connectsTo), blockingMode);
    }

    protected <T extends Comparable<T>> void addMultiLayerMultivariant(Holder<Block> holder, Property<T> property, Map<T, MultiLayerTexture> propertyTextures,
          ModelConnectionCondition connectsToCondition, BlockingMode blockingMode) {
        Map<PropertyValueList, MultiLayerTexture> mapped = new LinkedHashMap<>(propertyTextures.size());
        for (Entry<T, MultiLayerTexture> entry : propertyTextures.entrySet()) {
            mapped.put(PropertyValueList.of(property.value(entry.getKey())), entry.getValue());
        }
        addMultivariant(holder, mapped, connectsToCondition, blockingMode);
    }

    protected void addMultivariant(Holder<Block> holder, Map<PropertyValueList, MultiLayerTexture> propertyTextures, ModelConnectionCondition connectsToCondition,
          BlockingMode blockingMode) {
        Map<String, WeightedList<AthenaBlockModel>> mapped = new LinkedHashMap<>(propertyTextures.size());
        for (Entry<PropertyValueList, MultiLayerTexture> entry : propertyTextures.entrySet()) {
            mapped.put(entry.getKey().getKey(), WeightedList.of(entry.getValue().createModel(this, connectsToCondition, blockingMode)));
        }
        add(holder, new MultiVariantBlockModel(mapped));
    }

    protected final void addSimpleConnected(Holder<Block> holder, BlockingMode blockingMode) {
        add(holder.value(), simpleConnected(texture(holder), true, ModelConnectionCondition.SameState.INSTANCE, blockingMode));
    }

    protected void addSimpleConnected(Holder<Block> holder, TagKey<Block> connection, BlockingMode blockingMode) {
        addSimpleConnected(holder, true, connection, blockingMode);
    }

    protected void addSimpleConnected(Holder<Block> holder, boolean fourSlice, TagKey<Block> connection, BlockingMode blockingMode) {
        add(holder.value(), simpleConnected(texture(holder), fourSlice, connection, blockingMode));
    }

    protected Material modTexture(String path) {
        return new Material(id(path).withPrefix("block/"));
    }

    protected Identifier fourSlice(String path) {
        return id(path).withPrefix(MekanismHooks.ATHENA_MOD_ID + "/ctm/");
    }

    protected Identifier fortySevenSlice(String path) {
        return id(path).withPrefix(MekanismHooks.ATHENA_MOD_ID + "/ctm_full/");
    }

    protected AthenaBlockModel simpleConnected(String texture, boolean fourSlice, TagKey<Block> connection, BlockingMode blockingMode) {
        return simpleConnected(texture, fourSlice, new ModelConnectionCondition.Tag(connection), blockingMode);
    }

    protected AthenaBlockModel simpleConnected(String texture, boolean fourSlice, ModelConnectionCondition connectTo, BlockingMode blockingMode) {
        return simpleConnected(texture, fourSlice, AthenaModelAttributes.EMPTY, connectTo, blockingMode);
    }

    protected AthenaBlockModel simpleConnected(String texture, boolean fourSlice, TintProvider tintProvider, ModelConnectionCondition connectTo, BlockingMode blockingMode) {
        return simpleConnected(texture, fourSlice, new AthenaModelAttributes(Optional.of(tintProvider)), connectTo, blockingMode);
    }

    protected CtmProvider.Type fourSliceType(String texture) {
        return new FourSliceCtmProvider.Type(new CtmMaterials(
              modTexture(texture),
              new Material(fourSlice(texture))
        ));
    }

    protected AthenaBlockModel simpleConnected(String texture, boolean fourSlice, AthenaModelAttributes attributes, ModelConnectionCondition connectTo, BlockingMode blockingMode) {
        CtmProvider.Type ctmProviderType;
        if (fourSlice) {
            ctmProviderType = fourSliceType(texture);
        } else {
            ctmProviderType = new FourtySevenSliceCtmProvider.Type(Either.right(fortySevenSlice(texture)));
        }
        return new ConnectedBlockModel(new DirectionalCtmProviders(ctmProviderType), connectTo, attributes, blockingMode);
    }
\
    protected AthenaBlockModel unconnected(String texture, int lightLevel) {
        return new ConnectedBlockModel(new DirectionalCtmProviders(new SingleSpriteCtmProvider.Type(modTexture(texture))), False.INSTANCE,
              new AthenaModelAttributes(Optional.empty(), lightLevel), BlockingMode.IGNORE);
    }

    protected void addConnectedBlockSlabStairs(String texture, boolean fourSlice, Holder<Block> block, Holder<Block> slab, Holder<Block> stairs, TagKey<Block> connectsTo,
          TintProvider tintProvider, BlockingMode blockingMode) {
        addConnectedBlockSlabStairs(texture, fourSlice, block, slab, stairs, new ModelConnectionCondition.Tag(connectsTo),
              new AthenaModelAttributes(Optional.of(tintProvider)), blockingMode);
    }

    protected AthenaBlockModel weightedVariants(WeightedList<AthenaBlockModel> variants) {
        return new MultiVariantBlockModel(Map.of("", variants));
    }

    protected void addConnectedBlockSlabStairs(String texture, boolean fourSlice, Holder<Block> block, Holder<Block> slab, Holder<Block> stairs,
          ModelConnectionCondition connectTo, AthenaModelAttributes attributes, BlockingMode blockingMode) {
        CtmProvider.Type ctmProviderType;
        if (fourSlice) {
            ctmProviderType = fourSliceType(texture);
        } else {
            ctmProviderType = new FourtySevenSliceCtmProvider.Type(Either.right(fortySevenSlice(texture)));
        }
        DirectionalCtmProviders ctmProviders = new DirectionalCtmProviders(ctmProviderType);
        add(block, new ConnectedBlockSlabStairsModel(ctmProviders, connectTo, attributes, blockingMode));
        add(slab, new ConnectedBlockSlabStairsModel(ctmProviders, connectTo, attributes, blockingMode));
        add(stairs, new ConnectedBlockSlabStairsModel(ctmProviders, connectTo, attributes, blockingMode));
    }
}