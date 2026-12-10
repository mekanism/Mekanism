package mekanism.common.content.gear;

import com.mojang.serialization.MapCodec;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.ICustomModule.ModuleDispenseResult;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import mekanism.common.lib.transaction.TransactionHelper;
import mekanism.common.registries.MekanismDispenseBehaviors;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ModuleDispenseBehavior implements DispenseBehavior {

    public static final ModuleDispenseBehavior INSTANCE = new ModuleDispenseBehavior();

    private ModuleDispenseBehavior() {
    }

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack dispensed) {
        IModuleContainer moduleContainer = IModuleHelper.INSTANCE.getModuleContainer(dispensed);
        if (moduleContainer != null) {
            ItemAccess itemAccess = ItemAccess.forStack(dispensed);
            boolean preventDrop = false;
            for (IModule<?> module : moduleContainer.modules()) {
                if (module.isEnabled()) {
                    //Protect against any mods that might be doing transactional logic, such as if a custom dispenser validates it has enough energy before calling this method
                    try (Transaction transaction = TransactionHelper.openTransactionSafe()) {
                        ModuleDispenseResult result = onModuleDispense(module, itemAccess, source, transaction);
                        if (result == ModuleDispenseResult.HANDLED) {
                            transaction.commit();
                            return DispenseBehavior.DispenseResult.success(dispensed);
                        } else if (result == ModuleDispenseResult.FAIL_PREVENT_DROP) {
                            preventDrop = true;
                        }
                    }
                }
            }
            if (preventDrop) {
                return DispenseBehavior.DispenseResult.stoppingFailure();
            }
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    private <MODULE extends ICustomModule<MODULE>> ModuleDispenseResult onModuleDispense(IModule<MODULE> module, ItemAccess itemAccess, BlockSource source,
          TransactionContext transaction) {
        return module.getCustomInstance().onDispense(module, itemAccess, source, transaction);
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MekanismDispenseBehaviors.MODULE.value();
    }
}