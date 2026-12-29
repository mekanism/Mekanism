package mekanism.common.network.to_server;

import mekanism.api.functions.TriConsumer;
import mekanism.common.Mekanism;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.PacketUtils;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.qio.TileEntityQIORedstoneAdapter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.transfer.item.ItemResource;

/// Used for informing the server that an action including an item happened in a tile GUI
public record PacketTileGuiInteractItem(GuiInteractionItem itemInteraction, BlockPos pos, ItemResource extraItem) implements IMekanismPacket {

    public static final Type<PacketTileGuiInteractItem> TYPE = new Type<>(Mekanism.rl("tile_gui_interact_item"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketTileGuiInteractItem> STREAM_CODEC = StreamCodec.composite(
          GuiInteractionItem.STREAM_CODEC, packet -> packet.itemInteraction,
          BlockPos.STREAM_CODEC, packet -> packet.pos,
          ItemResource.STREAM_CODEC, packet -> packet.extraItem,
          PacketTileGuiInteractItem::new
    );

    public PacketTileGuiInteractItem(GuiInteractionItem interaction, BlockEntity tile, ItemResource itemType) {
        this(interaction, tile.getBlockPos(), itemType);
    }

    @Override
    public Type<PacketTileGuiInteractItem> type() {
        return TYPE;
    }

    @Override
    public void handle(IPayloadContext context) {
        Player player = context.player();
        if (PacketUtils.blockEntity(context, pos) instanceof TileEntityMekanism tile) {
            itemInteraction.consume(tile, player, extraItem);
        }
    }

    public enum GuiInteractionItem {
        DIGITAL_MINER_INVERSE_REPLACE_ITEM((tile, _, itemType) -> {
            if (tile instanceof TileEntityDigitalMiner miner) {
                miner.setInverseReplaceTarget(itemType.getItem());
            }
        }),
        QIO_REDSTONE_ADAPTER_STACK((tile, _, itemType) -> {
            if (tile instanceof TileEntityQIORedstoneAdapter redstoneAdapter) {
                redstoneAdapter.handleStackChange(itemType);
            }
        });

        public static final EnumStreamCodec<GuiInteractionItem> STREAM_CODEC = ByteBufCodecs.enumCodec(GuiInteractionItem.class, GuiInteractionItem::ordinal, ByIdMap.OutOfBoundsStrategy.WRAP);

        private final TriConsumer<TileEntityMekanism, Player, ItemResource> consumerForTile;

        GuiInteractionItem(TriConsumer<TileEntityMekanism, Player, ItemResource> consumerForTile) {
            this.consumerForTile = consumerForTile;
        }

        public void consume(TileEntityMekanism tile, Player player, ItemResource itemType) {
            consumerForTile.accept(tile, player, itemType);
        }
    }
}