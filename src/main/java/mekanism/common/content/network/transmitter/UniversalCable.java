package mekanism.common.content.network.transmitter;

import java.util.Collection;
import java.util.UUID;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.SerializationConstants;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.energy.BasicEnergyContainer;
import mekanism.common.content.network.EnergyNetwork;
import mekanism.common.lib.transaction.TransactionHelper;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.lib.transmitter.acceptor.AcceptorCache;
import mekanism.common.tier.CableTier;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.upgrade.transmitter.TransmitterUpgradeData;
import mekanism.common.upgrade.transmitter.UniversalCableUpgradeData;
import mekanism.common.util.EnumUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public class UniversalCable extends BufferedTransmitter<EnergyHandler, EnergyNetwork, Long, UniversalCable> implements IContentsListener,
      IUpgradeableTransmitter<UniversalCableUpgradeData> {

    public final CableTier tier;
    private final SaveShareJournal saveShareJournal;
    public final BasicEnergyContainer buffer;

    public UniversalCable(Holder<Block> blockProvider, TileEntityTransmitter tile) {
        this.tier = Attribute.getTierNN(blockProvider, CableTier.class);
        super(tile, TransmissionType.ENERGY);
        buffer = BasicEnergyContainer.create(getCapacity(), BasicEnergyContainer.notExternal, ConstantPredicates.alwaysTrue(), this);
        this.saveShareJournal = new SaveShareJournal();
    }

    @Override
    protected AcceptorCache<EnergyHandler> createAcceptorCache() {
        return new AcceptorCache<>(getTransmitterTile(), Capabilities.ENERGY.block());
    }

    @Override
    public CableTier getTier() {
        return tier;
    }

    @Override
    public void pullFromAcceptors(ServerLevel level) {
        if (!hasPullSide || getAvailablePull() <= 0) {
            return;
        }
        IEnergyContainer buffer = getContainer();
        AcceptorCache<EnergyHandler> acceptorCache = getAcceptorCache();
        for (Direction side : EnumUtils.DIRECTIONS) {
            if (!isConnectionType(side, ConnectionType.PULL)) {
                continue;
            }
            EnergyHandler connectedAcceptor = acceptorCache.getConnectedAcceptor(side);
            if (connectedAcceptor != null) {
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = connectedAcceptor.extract(getAvailablePull(), transaction);
                    if (extracted > 0 && buffer.insert(extracted, transaction, AutomationType.INTERNAL) == extracted) {
                        //If we received some resource and are able to insert it all, then actually extract it and insert it into our thing.
                        // Note: We extract first after simulating ourselves because if the target gave a faulty simulation value, we want to handle it properly
                        // and not accidentally dupe anything, and we know our simulation we just performed on taking it is valid
                        transaction.commit();
                        if (EnergyHandlerUtil.isFull(buffer)) {
                            break;
                        }
                    }
                }
            }
        }
    }

    private int getAvailablePull() {
        return getContainer().getNeededAsInt();
    }

    public IEnergyContainer getContainer() {
        return hasTransmitterNetwork() ? getTransmitterNetworkNN().energyContainer : buffer;
    }

    @Override
    public void onContentsChanged() {
        getTransmitterTile().setChanged();
    }

    @Override
    public UniversalCableUpgradeData getUpgradeData() {
        return new UniversalCableUpgradeData(redstoneReactive, getConnectionTypesRaw(), buffer);
    }

    @Override
    public boolean dataTypeMatches(TransmitterUpgradeData data) {
        return data instanceof UniversalCableUpgradeData;
    }

    @Override
    public void parseUpgradeData(UniversalCableUpgradeData data, TransactionContext transaction) {
        redstoneReactive = data.redstoneReactive;
        setConnectionTypesRaw(data.connectionTypes);
        buffer.copyContents(data.buffer, transaction);
    }

    @Override
    public void read(ValueInput input) {
        super.read(input);
        saveShareJournal.saveShare = input.getLongOr(SerializationConstants.ENERGY, 0);
        buffer.setEnergy(saveShareJournal.saveShare, null);
    }

    @Override
    public void write(ValueOutput output) {
        super.write(output);
        if (hasTransmitterNetwork()) {
            try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
                getTransmitterNetworkNN().validateSaveShares(this, getLevel(), transaction);
                transaction.commit();
            }
        }
        output.putLong(SerializationConstants.ENERGY, saveShareJournal.saveShare);
    }

    @Override
    public EnergyNetwork createNetworkByMerging(Collection<EnergyNetwork> networks) {
        return new EnergyNetwork(networks);
    }

    @Override
    public EnergyNetwork createEmptyNetworkWithID(UUID networkID) {
        return new EnergyNetwork(networkID);
    }

    @Override
    public Long releaseShare() {
        Long energy = getShare();
        buffer.setEnergy(0, null);
        return energy;
    }

    @Override
    public Long getShare() {
        return buffer.getAmountAsLong();
    }

    public SaveShareJournal startNewSaveShare(TransactionContext transaction) {
        saveShareJournal.markForNewSave(transaction);
        return saveShareJournal;
    }

    @Override
    public boolean noBufferOrFallback() {
        return getBufferWithFallback() == 0L;
    }

    @Override
    public Long getBufferWithFallback() {
        long buffer = getShare();
        //If we don't have a buffer try falling back to the network's buffer
        if (buffer == 0L && hasTransmitterNetwork()) {
            return getTransmitterNetworkNN().getBuffer();
        }
        return buffer;
    }

    @Override
    public void takeShare(@Nullable TransactionContext transaction) {
        if (hasTransmitterNetwork()) {
            EnergyNetwork transmitterNetwork = getTransmitterNetworkNN();
            if (!transmitterNetwork.energyContainer.isEmpty() && saveShareJournal.saveShare > 0) {
                //TODO: I believe I fixed the save share distribution bug that caused this to be necessary. If this comes back up look into it again
                // or reinstate the clamping
                //Clamp the value so that we can't error if the network's energy is less than the amount we are saving
                //saveShareJournal.saveShare = Math.min(transmitterNetwork.energyContainer.getAmountAsLong(), saveShareJournal.saveShare);
                transmitterNetwork.energyContainer.setEnergy(transmitterNetwork.energyContainer.getAmountAsLong() - saveShareJournal.saveShare, transaction);
                buffer.setEnergy(saveShareJournal.saveShare, transaction);
            }
        }
    }

    @Override
    public long getCapacity() {
        return tier.getCableCapacity();
    }

    @Override
    protected void handleContentsUpdateTag(EnergyNetwork network, ValueInput input) {
        super.handleContentsUpdateTag(network, input);
        network.energyContainer.setEnergy(input.getLongOr(SerializationConstants.ENERGY, 0L), null);
        network.currentScale = input.getFloatOr(SerializationConstants.SCALE, network.currentScale);
    }

    public class SaveShareJournal extends SnapshotJournal<Long> {

        private long saveShare = 0;

        private void markForNewSave(TransactionContext transaction) {
            updateSnapshots(transaction);
            saveShare = 0;
        }

        public Long accept(long amount, TransactionContext transaction) {
            if (amount == 0) {
                //If there is nothing being accepted (I don't think this ever happens, but validate it), fail
                return 0L;
            }
            long toAccept = Math.min(amount, getCapacity() - saveShare);
            if (toAccept > 0) {
                updateSnapshots(transaction);
                saveShare += toAccept;
            }
            return toAccept;
        }

        @Override
        protected Long createSnapshot() {
            return saveShare;
        }

        @Override
        protected void revertToSnapshot(Long snapshot) {
            this.saveShare = snapshot;
        }

        @Override
        protected final void onRootCommit(Long originalState) {
            super.onRootCommit(originalState);
            if (this.saveShare != originalState) {
                getTransmitterTile().markForSave();
            }
        }
    }
}