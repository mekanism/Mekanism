package mekanism.client.registration;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.MekanismDeferredRegister;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class MekanismDeferredDependentRegister<A, B> extends MekanismDeferredRegister<B> {

    public MekanismDeferredDependentRegister(ResourceKey<? extends Registry<B>> registryKey, String namespace) {
        super(registryKey, namespace);
    }

    public MekanismDeferredDependentRegister(ResourceKey<? extends Registry<B>> registryKey, String namespace,
          BiFunction<ResourceKey<? extends Registry<B>>, Identifier, ? extends MekanismDeferredHolder<B, ?>> holderCreator) {
        super(registryKey, namespace, holderCreator);
    }

    public final <I extends B> MekanismDeferredHolder<B, I> register(Holder<A> holder, Supplier<? extends I> sup) {
        return super.register(resolveName(holder), sup);
    }

    public final <I extends B> MekanismDeferredHolder<B, I> register(Holder<A> holder, Function<Identifier, ? extends I> func) {
        return super.register(resolveName(holder), func);
    }

    private String resolveName(Holder<A> holder) {
        Identifier identifier = holder.key().identifier();
        if (!identifier.getNamespace().equals(getNamespace())) {
            throw new IllegalArgumentException("Common object's namespace does not match register namespace " + getNamespace());
        }
        return identifier.getPath();
    }
}