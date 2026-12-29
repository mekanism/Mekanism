package mekanism.common.network.to_client;

import mekanism.common.Mekanism;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.tile.base.TileEntityUpdateable;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/// Based on [ClientboundBlockEntityDataPacket] and [net.minecraft.client.multiplayer.ClientPacketListener#handleBlockEntityData]
public record PacketUpdateTile(BlockPos pos, BlockEntityType<?> beType, CompoundTag updateTag) implements IMekanismPacket {

    public static final CustomPacketPayload.Type<PacketUpdateTile> TYPE = new CustomPacketPayload.Type<>(Mekanism.rl("update_tile"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketUpdateTile> STREAM_CODEC = StreamCodec.composite(
          BlockPos.STREAM_CODEC, PacketUpdateTile::pos,
          ByteBufCodecs.registry(Registries.BLOCK_ENTITY_TYPE), PacketUpdateTile::beType,
          ByteBufCodecs.TRUSTED_COMPOUND_TAG, PacketUpdateTile::updateTag,
          PacketUpdateTile::new
    );

    @Override
    public CustomPacketPayload.Type<PacketUpdateTile> type() {
        return TYPE;
    }

    @Override
    public void handle(IPayloadContext context) {
        Level world = context.player().level();
        //Only handle the update packet if the block is currently loaded (otherwise we would have the warning get logged in cases we don't want it to)
        if (WorldUtils.isBlockLoaded(world, pos)) {
            TileEntityUpdateable tile = WorldUtils.getTileEntity(TileEntityUpdateable.class, world, pos, true);
            if (tile == null) {
                Mekanism.logger.warn("Update tile packet received for position: {} in world: {}, but no valid tile was found. Expected: {}", pos,
                      world.dimension().identifier(), BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(beType));
            } else if (tile.getType() != beType) {
                Mekanism.logger.warn("Update tile packet received for position: {} in world: {}, but found tile of type {} instead of {}.", pos,
                      world.dimension().identifier(), BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(tile.getType()), BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(beType));
            } else {
                try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(tile.problemPath(), Mekanism.logger)) {
                    tile.handleUpdateTag(TagValueInput.create(reporter, world.registryAccess(), updateTag));
                }
            }
        }
    }
}