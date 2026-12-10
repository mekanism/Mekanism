package mekanism.additions.common.registries;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import mekanism.additions.common.block.BlockObsidianTNT.SpawnObsidianTNTDispenseBehavior;
import mekanism.additions.common.item.ItemBalloon.BalloonDispenserBehavior;
import mekanism.api.SerializationConstants;
import mekanism.api.text.EnumColor;
import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;

public class AdditionsDispenseBehaviors {

    private AdditionsDispenseBehaviors() {
    }

    public static final DeferredMapCodecRegister<DispenseBehavior> BEHAVIORS = new DeferredMapCodecRegister<>(Registries.DISPENSE_BEHAVIOR_TYPE, Mekanism.MODID);

    public static final DeferredMapCodecHolder<DispenseBehavior, SpawnObsidianTNTDispenseBehavior> OBSIDIAN_TNT = BEHAVIORS.registerUnitCodec("obsidian_tnt", () -> SpawnObsidianTNTDispenseBehavior.INSTANCE);
    public static final DeferredMapCodecHolder<DispenseBehavior, BalloonDispenserBehavior> BALLOON = BEHAVIORS.registerCodec("balloon", () -> RecordCodecBuilder.mapCodec(instance -> instance.group(
          EnumColor.CODEC.fieldOf(SerializationConstants.COLOR).forGetter(BalloonDispenserBehavior::color)
    ).apply(instance, BalloonDispenserBehavior::new)));
}