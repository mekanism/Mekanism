package mekanism.common.lib.frequency;

import java.util.List;
import java.util.UUID;
import mekanism.common.lib.frequency.Frequency.FrequencyIdentity;
import org.jspecify.annotations.Nullable;

public interface IFrequencyHandler {

    TileComponentFrequency getFrequencyComponent();

    @Nullable
    default <FREQ extends Frequency> FREQ getFrequency(FrequencyType<FREQ> type) {
        FREQ freq = getFrequencyComponent().getFrequency(type);
        if (freq != null) {
            if (!freq.isValid() || freq.isRemoved()) {
                //If a frequency is marked as removed or isn't valid, treat it as not being able to be looked up, even if the component hasn't ticked yet
                return null;
            }
        }
        return freq;
    }

    /// Sets or creates a frequency from the data using the given player as the frequency owner.
    default void setFrequency(FrequencyType<?> type, FrequencyIdentity data, @Nullable UUID player) {
        getFrequencyComponent().setFrequencyFromData(type, data, player);
    }

    /// Removes a frequency of the given type if it exists and the given player is the frequency owner.
    default void removeFrequency(FrequencyType<?> type, FrequencyIdentity data, UUID player) {
        getFrequencyComponent().removeFrequencyFromData(type, data, player);
    }

    default <FREQ extends Frequency> List<FREQ> getPublicCache(FrequencyType<FREQ> type) {
        return getFrequencyComponent().getPublicCache(type);
    }

    default <FREQ extends Frequency> List<FREQ> getTrustedCache(FrequencyType<FREQ> type) {
        return getFrequencyComponent().getTrustedCache(type);
    }

    default <FREQ extends Frequency> List<FREQ> getPrivateCache(FrequencyType<FREQ> type) {
        return getFrequencyComponent().getPrivateCache(type);
    }
}