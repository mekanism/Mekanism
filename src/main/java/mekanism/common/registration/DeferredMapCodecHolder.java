package mekanism.common.registration;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class DeferredMapCodecHolder<R, T extends R> extends MekanismDeferredHolder<MapCodec<? extends R>, MapCodec<T>> {

    protected DeferredMapCodecHolder(ResourceKey<? extends Registry<MapCodec<? extends R>>> registryKey, Identifier name) {
        super(registryKey, name);
    }
}