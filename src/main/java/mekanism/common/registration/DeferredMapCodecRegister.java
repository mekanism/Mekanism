package mekanism.common.registration;

import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class DeferredMapCodecRegister<T> extends MekanismDeferredRegister<MapCodec<? extends T>> {

    public DeferredMapCodecRegister(ResourceKey<? extends Registry<MapCodec<? extends T>>> registryKey, String namespace) {
        this(registryKey, namespace, DeferredMapCodecHolder::new);
    }

    public DeferredMapCodecRegister(ResourceKey<? extends Registry<MapCodec<? extends T>>> registryKey, String namespace,
          BiFunction<ResourceKey<? extends Registry<MapCodec<? extends T>>>, Identifier, ? extends DeferredMapCodecHolder<T, ? extends T>> holderCreator) {
        super(registryKey, namespace, holderCreator);
    }

    public <I extends T> DeferredMapCodecHolder<T, I> registerCodec(String name, Function<Identifier, MapCodec<I>> func) {
        return (DeferredMapCodecHolder<T, I>) super.register(name, func);
    }

    public <I extends T> DeferredMapCodecHolder<T, I> registerCodec(String name, Supplier<MapCodec<I>> sup) {
        return (DeferredMapCodecHolder<T, I>) register(name, sup);
    }

    public <I extends T> DeferredMapCodecHolder<T, I> registerUnitCodec(String name, Supplier<I> instanceSupplier) {
        return registerCodec(name, () -> MapCodec.unit(instanceSupplier));
    }
}