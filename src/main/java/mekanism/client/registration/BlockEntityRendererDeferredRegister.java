package mekanism.client.registration;

import java.util.function.Supplier;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntityRendererDeferredRegister extends MekanismDeferredDependentRegister<BlockEntityType<?>, BlockEntityRendererProvider<?, ?>> {

    public BlockEntityRendererDeferredRegister(String namespace) {
        super(ClientRegistries.BLOCK_ENTITY_RENDERER, namespace);
    }

    public <BE extends BlockEntity, STATE extends BlockEntityRenderState> MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<BE, STATE>>
    register(TileEntityTypeRegistryObject<? extends BE> holder,
          BlockEntityRendererProvider<BE, STATE> provider) {
        return register(holder, () -> provider);
    }

    public <BE extends BlockEntity, STATE extends BlockEntityRenderState> MekanismDeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<BE, STATE>>
    registerSimple(TileEntityTypeRegistryObject<? extends BE> holder, Supplier<? extends BlockEntityRenderer<BE, STATE>> provider) {
        return register(holder, (BlockEntityRendererProvider.Context _) -> provider.get());
    }
}