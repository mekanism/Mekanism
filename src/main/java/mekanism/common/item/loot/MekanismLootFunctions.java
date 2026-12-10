package mekanism.common.item.loot;

import java.util.Set;
import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class MekanismLootFunctions {

    public static final DeferredMapCodecRegister<LootItemFunction> REGISTER = new DeferredMapCodecRegister<>(Registries.LOOT_FUNCTION_TYPE, Mekanism.MODID);
    public static final Set<ContextKey<?>> BLOCK_ENTITY_LOOT_CONTEXT = Set.of(LootContextParams.BLOCK_ENTITY);

    public static final DeferredMapCodecHolder<LootItemFunction, PersonalStorageContentsLootFunction> PERSONAL_STORAGE = REGISTER.registerCodec("personal_storage_contents", () -> PersonalStorageContentsLootFunction.MAP_CODEC);
}